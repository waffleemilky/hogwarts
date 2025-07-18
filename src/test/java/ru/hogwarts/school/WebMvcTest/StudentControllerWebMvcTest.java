package ru.hogwarts.school.WebMvcTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.controller.StudentController;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static java.lang.reflect.Array.get;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.mock.http.server.reactive.MockServerHttpRequest.post;
import static org.springframework.mock.http.server.reactive.MockServerHttpRequest.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
public class StudentControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private StudentService studentService;

    @Test
    void createStudent_shouldReturnCreatedStudent() throws Exception {
        Student student = new Student(17, "Hermione Granger");
        student.setId(1L);

        when(studentService.create(any())).thenReturn(student);

        mockMvc.perform(post("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Hermione Granger"));
    }

    @Test
    void getStudentById_shouldReturnStudent() throws Exception {
        Student student = new Student(17, "Harry Potter");
        student.setId(1L);

        when(studentService.findStudentById(1L)).thenReturn(student);

        mockMvc.perform(get("/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harry Potter"));
    }

    @Test
    void updateStudent_shouldReturnUpdatedStudent() throws Exception {
        Student updated = new Student(18, "Ron Weasley");
        updated.setId(1L);

        when(studentService.update(any())).thenReturn(updated);

        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ron Weasley"))
                .andExpect(jsonPath("$.age").value(18));
    }

    @Test
    void deleteStudent_shouldReturnNoContent() throws Exception {
        doNothing().when(studentService).delete(1L);

        mockMvc.perform(delete("/student/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void findStudentsByAgeBetween_shouldReturnFilteredStudents() throws Exception {
        List<Student> students = Arrays.asList(
                new Student(17, "Draco Malfoy"),
                new Student(16, "Pansy Parkinson")
        );

        when(studentService.findStudentsByAgeBetween(16, 17))
                .thenReturn(students);

        mockMvc.perform(get("/student/age-between?min=16&max=17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Draco Malfoy"))
                .andExpect(jsonPath("$[1].name").value("Pansy Parkinson"));
    }

    @Test
    void getStudentFaculty_shouldReturnFaculty() throws Exception {
        Faculty faculty = new Faculty("Slytherin", "Green");
        faculty.setId(2L);

        when(studentService.getStudentFaculty(1L)).thenReturn(faculty);

        mockMvc.perform(get("/student/1/faculty"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Slytherin"))
                .andExpect(jsonPath("$.color").value("Green"));
    }
}
