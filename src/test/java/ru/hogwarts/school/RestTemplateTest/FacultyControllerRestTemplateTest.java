package ru.hogwarts.school.RestTemplateTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class FacultyControllerRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    private final String BASE_URL = "http://localhost:";

    @BeforeEach
    void setUp() {
        facultyRepository.deleteAll();
    }

    @Test
    void searchFaculties_shouldReturnMatchingResults() {
        facultyRepository.save(new Faculty("Gryffindor", "Red"));
        facultyRepository.save(new Faculty("Slytherin", "Green"));

        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                BASE_URL + port + "/faculty/search?query=RED",
                Faculty[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Faculty[] faculties = response.getBody();
        assertEquals(1, faculties.length);
        assertEquals("Gryffindor", faculties[0].getName());
    }

    @Test
    void getFacultyStudents_shouldReturnStudentsList() {
        Faculty faculty = facultyRepository.save(new Faculty("Hufflepuff", "Yellow"));

        ResponseEntity<Object[]> response = restTemplate.getForEntity(
                BASE_URL + port + "/faculty/" + faculty.getId() + "/students",
                Object[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
    }
}
