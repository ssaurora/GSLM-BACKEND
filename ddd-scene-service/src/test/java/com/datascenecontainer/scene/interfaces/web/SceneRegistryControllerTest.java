package com.datascenecontainer.scene.interfaces.web;

import com.datascenecontainer.scene.application.service.SceneRegistryService;
import com.datascenecontainer.scene.domain.registry.model.SceneRegistry;
import com.datascenecontainer.scene.domain.shared.PageInfo;
import com.datascenecontainer.scene.domain.shared.SceneType;
import com.datascenecontainer.scene.interfaces.web.dto.CreateSceneDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SceneRegistryController.class)
public class SceneRegistryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SceneRegistryService sceneRegistryService;

    @Autowired
    private ObjectMapper objectMapper;

    private SceneRegistry mockSceneRegistry;

    @BeforeEach
    void setUp() {
        mockSceneRegistry = new SceneRegistry();
        mockSceneRegistry.setId("scene-123");
        mockSceneRegistry.setName("Test Scene");
        mockSceneRegistry.setType(SceneType.VISUALIZATION);
        mockSceneRegistry.setCreatedUser("user-001");
        mockSceneRegistry.setCreatedTime("2023-10-01 12:00:00");
        mockSceneRegistry.setUpdatedTime("2023-10-01 12:00:00");
    }

    @Test
    void testCreateScene() throws Exception {
        CreateSceneDTO dto = new CreateSceneDTO();
        dto.setName("Test Scene");
        dto.setType(SceneType.VISUALIZATION);
        dto.setUserId("user-001");

        when(sceneRegistryService.createScene(any(CreateSceneDTO.class))).thenReturn(mockSceneRegistry);

        mockMvc.perform(post("/scene/registry/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value("scene-123"))
                .andExpect(jsonPath("$.data.name").value("Test Scene"));
    }

    @Test
    void testGetList() throws Exception {
        PageInfo<SceneRegistry> pageInfo = new PageInfo<>();
        pageInfo.setList(Collections.singletonList(mockSceneRegistry));
        pageInfo.setTotal(1);

        when(sceneRegistryService.getSceneList(anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(pageInfo);

        mockMvc.perform(get("/scene/registry/list")
                .param("userId", "user-001")
                .param("keyword", "Test")
                .param("pageIndex", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].id").value("scene-123"))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void testDeleteScene() throws Exception {
        doNothing().when(sceneRegistryService).deleteScene(anyString(), anyString());

        mockMvc.perform(delete("/scene/registry/delete/scene-123")
                .param("userId", "user-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("删除成功"));
    }
}
