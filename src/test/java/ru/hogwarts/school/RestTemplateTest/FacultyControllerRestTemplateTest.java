package ru.hogwarts.school.RestTemplateTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class FacultyControllerRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    private String baseUrl;
    private Faculty gryffindor;
    private Faculty slytherin;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/faculty";
        facultyRepository.deleteAll();
        studentRepository.deleteAll();

        gryffindor = facultyRepository.save(new Faculty(1,"Gryffindor", "Red"));
        slytherin = facultyRepository.save(new Faculty(2,"Slytherin", "Green"));

        Student harry = new Student(3,"Harry Potter", 17);
        harry.setFaculty(gryffindor);
        studentRepository.save(harry);

        Student draco = new Student(4,"Draco Malfoy", 17);
        draco.setFaculty(slytherin);
        studentRepository.save(draco);
    }

    @Test
    void createFaculty_shouldCreateAndReturnFaculty() {
        Faculty newFaculty = new Faculty(5,"Hufflepuff", "Yellow");

        ResponseEntity<Faculty> response = restTemplate.postForEntity(
                baseUrl,
                newFaculty,
                Faculty.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Faculty created = response.getBody();
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("Hufflepuff", created.getName());

        Optional<Faculty> fromDb = facultyRepository.findById(created.getId());
        assertTrue(fromDb.isPresent());
        assertEquals("Yellow", fromDb.get().getColor());
    }

    @Test
    void getFacultyById_shouldReturnFaculty() {
        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                baseUrl + "/" + gryffindor.getId(),
                Faculty.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Faculty faculty = response.getBody();
        assertNotNull(faculty);
        assertEquals("Gryffindor", faculty.getName());
        assertEquals("Red", faculty.getColor());
    }

    @Test
    void getFacultyById_shouldReturnNotFoundForInvalidId() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/999",
                String.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Faculty not found"));
    }

    @Test
    void updateFaculty_shouldUpdateAndReturnFaculty() {
        Faculty updated = new Faculty(6,"Gryffindor Updated", "Scarlet");
        updated.setId(gryffindor.getId());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Faculty> request = new HttpEntity<>(updated, headers);

        ResponseEntity<Faculty> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.PUT,
                request,
                Faculty.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Faculty result = response.getBody();
        assertNotNull(result);
        assertEquals("Gryffindor Updated", result.getName());
        assertEquals("Scarlet", result.getColor());

        Optional<Faculty> fromDb = facultyRepository.findById(gryffindor.getId());
        assertTrue(fromDb.isPresent());
        assertEquals("Scarlet", fromDb.get().getColor());
    }

    @Test
    void deleteFaculty_shouldDeleteFaculty() {
        restTemplate.delete(baseUrl + "/" + slytherin.getId());

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                baseUrl + "/" + slytherin.getId(),
                Faculty.class
        );
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(facultyRepository.existsById(slytherin.getId()));
    }

    @Test
    void getAllFaculties_shouldReturnAllFaculties() {
        ResponseEntity<List<Faculty>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<Faculty> faculties = response.getBody();
        assertNotNull(faculties);
        assertEquals(2, faculties.size());
        assertTrue(faculties.stream().anyMatch(f -> f.getName().equals("Gryffindor")));
        assertTrue(faculties.stream().anyMatch(f -> f.getName().equals("Slytherin")));
    }

    @Test
    void searchFaculties_shouldReturnMatchingFaculties() {
        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                baseUrl + "/search?query=red",
                Faculty[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Faculty[] faculties = response.getBody();
        assertNotNull(faculties);
        assertEquals(1, faculties.length);
        assertEquals("Gryffindor", faculties[0].getName());
    }

    @Test
    void searchFaculties_shouldBeCaseInsensitive() {
        ResponseEntity<Faculty[]> response = restTemplate.getForEntity(
                baseUrl + "/search?query=GREEN",
                Faculty[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Faculty[] faculties = response.getBody();
        assertNotNull(faculties);
        assertEquals(1, faculties.length);
        assertEquals("Slytherin", faculties[0].getName());
    }

    @Test
    void getFacultyStudents_shouldReturnStudents() {
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/" + gryffindor.getId() + "/students",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(1, students.length);
        assertEquals("Harry Potter", students[0].getName());
    }

    @Test
    void getFacultyStudents_shouldReturnEmptyListForFacultyWithoutStudents() {
        Faculty ravenclaw = facultyRepository.save(new Faculty(7,"Ravenclaw", "Blue"));

        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/" + ravenclaw.getId() + "/students",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(0, students.length);
    }
}
