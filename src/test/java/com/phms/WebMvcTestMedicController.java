package com.phms;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.phms.controller.medic.MedicController;
import com.phms.pojo.Medic;
import com.phms.repository.MedicRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phms.config.MyBatisConfiguration;

@SpringBootTest(classes = {PhmsApp.class, MyBatisConfiguration.class})
@AutoConfigureMockMvc
public class WebMvcTestMedicController {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private MedicRepository medicRepository;

    @Test
    public void saveTest() throws Exception {
        Medic medic = new Medic();
        medic.setMedicId(1);
        medic.setMedic_name("阿司匹林");
        medic.setMedic_price("10.00");
        medic.setMedic_info("解热镇痛药");
        
        ObjectMapper mapper = new ObjectMapper();
        mvc.perform(post("/medic/save")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .content(mapper.writeValueAsString(medic)))
            .andExpect(status().isOk())
            .andDo(print());
    }

    @Test
    public void getMedic() throws Exception {
        Medic medic = new Medic();
        medic.setMedicId(1);
        medic.setMedic_name("阿司匹林");
        medic.setMedic_price("10.00");
        medic.setMedic_info("解热镇痛药");
        
        given(medicRepository.findById(1)).willReturn(java.util.Optional.of(medic));
        mvc.perform(get("/medic/getOne/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .accept(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.medic_name").value("阿司匹林"))
            .andDo(print());
    }
}