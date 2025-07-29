package ru.hogwarts.school.WebMvcTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.controller.FacultyController;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.FacultyService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static java.lang.reflect.Array.get;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FacultyController.class)
public class FacultyControllerWebMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private FacultyService facultyService;

    @Test
    void createFaculty_shouldReturnCreatedFaculty() throws Exception {
        Faculty faculty = new Faculty(1,"Ravenclaw", "Blue");
        faculty.setId(1L);

        when(facultyService.create(any())).thenReturn(faculty);

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faculty)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ravenclaw"));
    }

    @Test
    void getFacultyById_shouldReturnFaculty() throws Exception {
        Faculty faculty = new Faculty(2,"Hufflepuff", "Yellow");
        faculty.setId(2L);

        when(facultyService.findById(2L)).thenReturn(faculty);

        mockMvc.perform(get("/faculty/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hufflepuff"))
                .andExpect(jsonPath("$.color").value("Yellow"));
    }

    @Test
    void updateFaculty_shouldReturnUpdatedFaculty() throws Exception {
        Faculty updated = new Faculty(3,"Gryffindor", "Scarlet");
        updated.setId(1L);

        when(facultyService.update(any())).thenReturn(updated);

        mockMvc.perform(put("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("Scarlet"));
    }

    @Test
    void deleteFaculty_shouldReturnNoContent() throws Exception {
        doNothing().when(facultyService).delete(1L);

        mockMvc.perform(delete("/faculty/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void searchFaculties_shouldReturnMatchingResults() throws Exception {
        List<Faculty> faculties = Arrays.asList(
                new Faculty(4,"Gryffindor", "Red"),
                new Faculty(5,"Bloody Baron", "Red")
        );

        when(facultyService.searchFaculties("red"))
                .thenReturn(faculties);

        mockMvc.perform(get("/faculty/search?query=red"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Gryffindor"))
                .andExpect(jsonPath("$[1].name").value("Bloody Baron"));
    }

    @Test
    void getFacultyStudents_shouldReturnStudents() throws Exception {
        List<Student> students = Arrays.asList(
                new Student(6,"Harry Potter", 17),
                new Student(7,"Hermione Granger", 17)
        );

        when(facultyService.getFacultyStudents(1L))
                .thenReturn(students);

        mockMvc.perform(get("/faculty/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Harry Potter"))
                .andExpect(jsonPath("$[1].name").value("Hermione Granger"));
    }
}
