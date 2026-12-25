package com.employee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployeeDataServiceApplicationTests {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private EmployeeRepository employees;

    @Test
    void storesAndListsTrimmedFields() throws Exception {
        mvc.perform(post("/add").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": " Sam ", "role": " Analyst "}
                """)).andExpect(status().isOk());
        mvc.perform(get("/all")).andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].id").isNumber())
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].name").value("Sam"))
                .andExpect(MockMvcResultMatchers.jsonPath("$[0].role").value("Analyst"));
    }

    @Test
    void rejectsClientIdentifiersWithoutChangingTheExistingRecord() throws Exception {
        var saved = employees.saveAndFlush(new Employee("Original", "Analyst"));
        mvc.perform(post("/add").contentType(MediaType.APPLICATION_JSON).content("""
                {"id": %d, "name": "Replacement", "role": "Designer"}
                """.formatted(saved.getId()))).andExpect(status().isBadRequest());
        assertEquals(1, employees.count());
        assertEquals("Original", employees.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void rejectsBlankFieldsAndNonReadMethodsOnTheList() throws Exception {
        mvc.perform(post("/add").contentType(MediaType.APPLICATION_JSON).content("""
                {"name": "", "role": "Analyst"}
                """)).andExpect(status().isBadRequest());
        mvc.perform(post("/all")).andExpect(status().isMethodNotAllowed());
        assertEquals(0, employees.count());
    }
}
