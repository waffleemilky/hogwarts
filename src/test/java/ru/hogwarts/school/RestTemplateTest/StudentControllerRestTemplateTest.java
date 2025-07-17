package ru.hogwarts.school.RestTemplateTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.util.AssertionErrors.assertEquals;

@SpringBootTest(webEnvironment = RANDOM_PORT)
class StudentControllerRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    private final String BASE_URL = "http://localhost:";

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    void createStudent_shouldReturnCreatedStudent() {
        Student student = new Student(17, "Harry Potter");

        ResponseEntity<Student> response = restTemplate.postForEntity(
                BASE_URL + port + "/student",
                student,
                Student.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody().getId());
        assertEquals("Harry Potter", response.getBody().getName());
    }

    @Test
    void getStudentsByAgeBetween_shouldReturnFilteredList() {
        studentRepository.save(new Student(16, "Ron Weasley"));
        studentRepository.save(new Student(17, "Draco Malfoy"));
        studentRepository.save(new Student(15, "Luna Lovegood"));

        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                BASE_URL + port + "/student/age-between?min=16&max=17",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertEquals(2, students.length);
        assertTrue(Arrays.stream(students).anyMatch(s -> s.getName().equals("Ron Weasley")));
        assertTrue(Arrays.stream(students).anyMatch(s -> s.getName().equals("Draco Malfoy")));
    }
}
