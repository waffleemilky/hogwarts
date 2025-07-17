package ru.hogwarts.school.WebMvcTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.controller.FacultyController;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.FacultyService;

import java.util.Collections;

import static java.lang.reflect.Array.get;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FacultyController.class)
class FacultyControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FacultyService facultyService;

    @Test
    void searchFaculties_shouldReturnList() throws Exception {
        Faculty faculty = new Faculty("Ravenclaw", "Blue");

        when(facultyService.searchFaculties(anyString()))
                .thenReturn(Collections.singletonList(faculty));

        mockMvc.perform(get("/faculty/search")
                        .param("query", "BLUE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ravenclaw"));
    }

    @Test
    void getFacultyStudents_shouldReturnStudents() throws Exception {
        when(facultyService.getFacultyStudents(any(Long.class)))
                .thenReturn(Collections.singletonList(new Student("Cho Chang", 16)));

        mockMvc.perform(get("/faculty/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cho Chang"));
    }
}
