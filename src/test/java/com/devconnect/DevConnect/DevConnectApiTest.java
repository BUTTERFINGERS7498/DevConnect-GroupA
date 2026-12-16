package com.devconnect.DevConnect;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DevConnectApiTest {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(1000);

    private final ObjectMapper json = new ObjectMapper();

    @Autowired
    private MockMvc mvc;

    @Test
    void developerAndProjectModulesRoundTrip() throws Exception {
        Map<String, Object> ada = developer("Ada Lovelace", List.of("Java", "Spring"));
        MvcResult created = mvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(ada)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value(ada.get("email")))
                .andExpect(jsonPath("$.phoneNumber").value(ada.get("phoneNumber")))
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andExpect(jsonPath("$.activeProjectCount").value(0))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.projectsOwned").doesNotExist())
                .andReturn();

        long adaId = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(ada)))
                .andExpect(status().isConflict());

        Map<String, Object> invalid = developer("No Name", List.of());
        invalid.put("name", "");
        mvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        MvcResult storedDeveloper = mvc.perform(get("/api/v1/developers/" + adaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(adaId))
                .andReturn();
        String createdAt = json.readTree(storedDeveloper.getResponse().getContentAsString()).get("createdAt").asText();

        mvc.perform(get("/api/v1/developers/999999"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + adaId + ")]").exists());

        mvc.perform(get("/api/v1/developers/search").param("skill", "spring").param("name", "Ada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(adaId));

        mvc.perform(get("/api/v1/developers/search").param("skill", "cobol"))
                .andExpect(status().isNotFound());

        Map<String, Object> replacement = developer("Ada Byron", List.of("Java"));
        replacement.put("bio", "Replaced bio");
        replacement.put("yearsOfExperience", 12);
        mvc.perform(put("/api/v1/developers/" + adaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(replacement)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(adaId))
                .andExpect(jsonPath("$.name").value("Ada Byron"))
                .andExpect(jsonPath("$.createdAt").value(createdAt))
                .andExpect(jsonPath("$.skills[0]").value("Java"));

        mvc.perform(patch("/api/v1/developers/" + adaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\":\"Patched bio\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Patched bio"))
                .andExpect(jsonPath("$.name").value("Ada Byron"))
                .andExpect(jsonPath("$.createdAt").value(createdAt));

        mvc.perform(patch("/api/v1/developers/" + adaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"githubUrl\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.githubUrl").value(nullValue()))
                .andExpect(jsonPath("$.bio").value("Patched bio"));

        mvc.perform(patch("/api/v1/developers/" + adaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":null}"))
                .andExpect(status().isBadRequest());

        Map<String, Object> grace = developer("Grace Hopper", List.of("Cobol"));
        MvcResult graceResult = mvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(grace)))
                .andExpect(status().isCreated())
                .andReturn();
        long graceId = json.readTree(graceResult.getResponse().getContentAsString()).get("id").asLong();

        Map<String, Object> project = new LinkedHashMap<>();
        project.put("projectTitle", "Compiler");
        project.put("description", "A small compiler");
        project.put("githubUrl", "https://github.com/example/compiler");
        project.put("ownerId", adaId);
        project.put("techStack", List.of("Java"));
        project.put("memberIds", List.of(graceId));

        MvcResult projectResult = mvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(project)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.ownerId").value(adaId))
                .andExpect(jsonPath("$.ownerName").value("Ada Byron"))
                .andExpect(jsonPath("$.techStack[0]").value("Java"))
                .andExpect(jsonPath("$.members.length()").value(2))
                .andExpect(jsonPath("$.owner").doesNotExist())
                .andReturn();
        long projectId = json.readTree(projectResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult storedProject = mvc.perform(get("/api/v1/projects/" + projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Compiler"))
                .andReturn();
        String projectCreatedAt = json.readTree(storedProject.getResponse().getContentAsString()).get("createdAt").asText();

        mvc.perform(get("/api/v1/projects/999999"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/projects/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + projectId + ")]").exists());

        mvc.perform(get("/api/v1/projects/search").param("skill", "haskell"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/projects/developers/" + graceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(projectId));

        mvc.perform(get("/api/v1/projects/developers/" + adaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + projectId + ")]").exists());

        mvc.perform(get("/api/v1/projects/developers/999999"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/developers/" + adaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeProjectCount").value(1));

        mvc.perform(patch("/api/v1/projects/" + projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"Patched description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.projectTitle").value("Compiler"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/example/compiler"))
                .andExpect(jsonPath("$.createdAt").value(projectCreatedAt));

        Map<String, Object> fullProject = new LinkedHashMap<>();
        fullProject.put("projectTitle", "Compiler v2");
        fullProject.put("description", "Full replacement");
        fullProject.put("githubUrl", null);
        fullProject.put("ownerId", graceId);
        fullProject.put("techStack", List.of("Cobol"));
        fullProject.put("memberIds", List.of(adaId));
        mvc.perform(put("/api/v1/projects/" + projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(fullProject)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.projectTitle").value("Compiler v2"))
                .andExpect(jsonPath("$.ownerId").value(graceId))
                .andExpect(jsonPath("$.createdAt").value(projectCreatedAt))
                .andExpect(jsonPath("$.githubUrl").value(nullValue()));

        Map<String, Object> missingOwner = new LinkedHashMap<>(project);
        missingOwner.put("ownerId", 999999);
        mvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(missingOwner)))
                .andExpect(status().isNotFound());
    }

    private Map<String, Object> developer(String name, List<String> skills) {
        int n = SEQUENCE.incrementAndGet();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("email", "dev" + n + "@devconnect.test");
        body.put("phoneNumber", "+9198" + String.format("%08d", n));
        body.put("bio", "Builds software");
        body.put("githubUrl", "https://github.com/dev" + n);
        body.put("linkedInUrl", "https://www.linkedin.com/in/dev" + n);
        body.put("yearsOfExperience", 5);
        body.put("skills", skills);
        return body;
    }
}
