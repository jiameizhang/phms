package com.phms;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import com.phms.pojo.Medic;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(classes = PhmsApp.class)
public class SpringBootTestMedicController {
    
    @Autowired
    private WebApplicationContext wac;
    private MockMvc mvc;
    
    @BeforeEach
    public void initMockMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }
    
    @Test
    public void saveTest() throws Exception {
        Medic medic = new Medic();
        medic.setMedicId(1);
        medic.setMedic_name("阿司匹林");
        medic.setMedic_price("10.00");
        medic.setMedic_info("解热镇痛药");
        
        ObjectMapper mapper = new ObjectMapper();
        mvc.perform(post("/medic/save")
                .contentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
                .accept(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
                .content(mapper.writeValueAsString(medic)))
            .andExpect(status().isOk())
            .andDo(print());
    }
    
    @Test
    public void getMedic() throws Exception {
        mvc.perform(get("/medic/getOne/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
                .accept(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.medic_name").value("阿司匹林"))
            .andDo(print());
    }
}