package citic.famc.evaluation.controller;

import citic.famc.evaluation.dto.SystemDTO;
import citic.famc.evaluation.entity.System;
import citic.famc.evaluation.repository.SystemRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("evaluation")
@TestPropertySource(locations = "classpath:application-evaluation.yml")
@Transactional
class SystemControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SystemRepository systemRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long testSystemId;

    @BeforeEach
    void setUp() {
        System system = new System();
        system.setSystemName("测试系统");
        system.setSystemCode("TEST-001");
        system.setDescription("测试描述");
        system.setOwner("测试负责人");
        system.setBusinessType("测试业务");
        System saved = systemRepository.save(system);
        testSystemId = saved.getId();
    }

    @Test
    void testCreateSystem() throws Exception {
        SystemDTO dto = new SystemDTO();
        dto.setSystemName("新测试系统");
        dto.setSystemCode("TEST-002");
        dto.setDescription("新系统描述");
        dto.setOwner("新负责人");
        dto.setBusinessType("新业务");

        mockMvc.perform(post("/api/systems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.data.systemName").value("新测试系统"));
    }

    @Test
    void testGetSystem() throws Exception {
        mockMvc.perform(get("/api/systems/{id}", testSystemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.systemName").value("测试系统"))
                .andExpect(jsonPath("$.data.systemCode").value("TEST-001"));
    }

    @Test
    void testUpdateSystem() throws Exception {
        SystemDTO dto = new SystemDTO();
        dto.setSystemName("更新后的系统");
        dto.setSystemCode("TEST-001");
        dto.setDescription("更新描述");
        dto.setOwner("新负责人");

        mockMvc.perform(put("/api/systems/{id}", testSystemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.systemName").value("更新后的系统"));
    }

    @Test
    void testDeleteSystem() throws Exception {
        mockMvc.perform(delete("/api/systems/{id}", testSystemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(get("/api/systems/{id}", testSystemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    void testListSystems() throws Exception {
        mockMvc.perform(get("/api/systems")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThan(0))));
    }

    @Test
    void testSearchSystems() throws Exception {
        mockMvc.perform(get("/api/systems")
                        .param("page", "0")
                        .param("size", "10")
                        .param("systemName", "测试系统"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.content[0].systemName").value("测试系统"));
    }
}
