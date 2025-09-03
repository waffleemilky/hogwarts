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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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

    @Autowired
    private FacultyRepository facultyRepository;

    private String baseUrl;
    private Student harry;
    private Student hermione;
    private Faculty gryffindor;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/student";
        studentRepository.deleteAll();
        facultyRepository.deleteAll();

        gryffindor = facultyRepository.save(new Faculty(1,"Gryffindor", "Red"));

        harry = new Student(2,"Harry Potter", 17);
        harry.setFaculty(gryffindor);
        harry = studentRepository.save(harry);

        hermione = new Student(3,"Hermione Granger", 17);
        hermione.setFaculty(gryffindor);
        hermione = studentRepository.save(hermione);

        studentRepository.save(new Student(4,"Draco Malfoy", 17));
    }

    @Test
    void createStudent_shouldCreateAndReturnStudent() {
        Student newStudent = new Student(5,"Ron Weasley", 16);

        ResponseEntity<Student> response = restTemplate.postForEntity(
                baseUrl,
                newStudent,
                Student.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Student created = response.getBody();
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("Ron Weasley", created.getName());
        assertEquals(16, created.getAge());

        Optional<Student> fromDb = studentRepository.findById(created.getId());
        assertTrue(fromDb.isPresent());
        assertEquals(16, fromDb.get().getAge());
    }

    @Test
    void getStudentById_shouldReturnStudent() {
        ResponseEntity<Student> response = restTemplate.getForEntity(
                baseUrl + "/" + harry.getId(),
                Student.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student student = response.getBody();
        assertNotNull(student);
        assertEquals("Harry Potter", student.getName());
        assertEquals(17, student.getAge());
    }

    @Test
    void getStudentById_shouldReturnNotFoundForInvalidId() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                baseUrl + "/999",
                String.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody().contains("Student not found"));
    }

    @Test
    void updateStudent_shouldUpdateAndReturnStudent() {
        Student updated = new Student(8,"Harry Potter Updated", 18);
        updated.setId(harry.getId());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Student> request = new HttpEntity<>(updated, headers);

        ResponseEntity<Student> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.PUT,
                request,
                Student.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student result = response.getBody();
        assertNotNull(result);
        assertEquals("Harry Potter Updated", result.getName());
        assertEquals(18, result.getAge());

        Optional<Student> fromDb = studentRepository.findById(harry.getId());
        assertTrue(fromDb.isPresent());
        assertEquals(18, fromDb.get().getAge());
    }

    @Test
    void deleteStudent_shouldDeleteStudent() {
        restTemplate.delete(baseUrl + "/" + hermione.getId());

        ResponseEntity<Student> response = restTemplate.getForEntity(
                baseUrl + "/" + hermione.getId(),
                Student.class
        );
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(studentRepository.existsById(hermione.getId()));
    }

    @Test
    void getAllStudents_shouldReturnAllStudents() {
        ResponseEntity<List<Student>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<Student> students = response.getBody();
        assertNotNull(students);
        assertEquals(3, students.size());
    }

    @Test
    void findStudentsByAge_shouldReturnFilteredStudents() {
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/age?age=17",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(3, students.length);
        assertEquals("Harry Potter", students[0].getName());
    }

    @Test
    void findStudentsByAgeBetween_shouldReturnFilteredStudents() {
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/age-between?min=16&max=17",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(3, students.length);
    }

    @Test
    void findStudentsByAgeBetween_shouldReturnEmptyListForNoMatches() {
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/age-between?min=10&max=12",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(0, students.length);
    }

    @Test
    void getStudentFaculty_shouldReturnFaculty() {
        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                baseUrl + "/" + harry.getId() + "/faculty",
                Faculty.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Faculty faculty = response.getBody();
        assertNotNull(faculty);
        assertEquals("Gryffindor", faculty.getName());
    }

    @Test
    void getStudentsByNameContaining_shouldReturnFilteredStudents() {
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/name-containing?letter=pot",
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(1, students.length);
        assertEquals("Harry Potter", students[0].getName());
    }

    @Test
    void getStudentsByFaculty_shouldReturnStudents() {
        ResponseEntity<Student[]> response = restTemplate.getForEntity(
                baseUrl + "/by-faculty?facultyId=" + gryffindor.getId(),
                Student[].class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Student[] students = response.getBody();
        assertNotNull(students);
        assertEquals(2, students.length);
        assertTrue(List.of(students).stream()
                .anyMatch(s -> s.getName().equals("Harry Potter")));
        assertTrue(List.of(students).stream()
                .anyMatch(s -> s.getName().equals("Hermione Granger")));
    }
}