package com.ortho.platform;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Course page (outline), lesson gating and per-user progress / completion. */
@SpringBootTest
@AutoConfigureMockMvc
class CoursePlayerProgressFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void member_browses_course_enrolls_and_completes_it() throws Exception {
        String admin =
                token(
                        mockMvc.perform(
                                        json(post("/api/auth/login"))
                                                .content(
                                                        "{\"email\":\"admin@ortho.local\","
                                                                + "\"password\":\"ChangeMe123!\"}"))
                                .andExpect(status().isOk())
                                .andReturn());

        String courseId =
                field(
                        mockMvc.perform(
                                        auth(json(post("/api/courses")), admin)
                                                .content(
                                                        "{\"title\":\"Bégaiement\",\"slug\":\"begaiement-101\","
                                                                + "\"accessType\":\"PUBLIC\","
                                                                + "\"thumbnailUrl\":\"https://img.example/b.png\"}"))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.thumbnailUrl").value("https://img.example/b.png"))
                                .andReturn(),
                        "id");
        mockMvc.perform(auth(post("/api/courses/" + courseId + "/publish"), admin))
                .andExpect(status().isOk());

        String lesson2 = addLesson(admin, courseId, "Leçon 2", 2);
        String lesson1 = addLesson(admin, courseId, "Leçon 1", 1);

        // Anonymous visitor sees the ordered playlist but cannot open private lessons.
        mockMvc.perform(get("/api/courses/" + courseId + "/outline"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course.title").value("Bégaiement"))
                .andExpect(jsonPath("$.lessons.length()").value(2))
                .andExpect(jsonPath("$.lessons[0].id").value(lesson1))
                .andExpect(jsonPath("$.lessons[0].description").value("Description Leçon 1"))
                .andExpect(jsonPath("$.lessons[0].accessible").value(false))
                .andExpect(jsonPath("$.enrolled").value(false))
                .andExpect(jsonPath("$.progress").doesNotExist());

        // Anonymous playback of a private lesson is refused by the content-access policy.
        mockMvc.perform(get("/api/content/" + lesson1 + "/playback"))
                .andExpect(status().is4xxClientError());

        String member =
                token(
                        mockMvc.perform(
                                        json(post("/api/auth/register"))
                                                .content(
                                                        "{\"email\":\"player@ortho.local\","
                                                                + "\"password\":\"password123\","
                                                                + "\"firstName\":\"Pia\",\"lastName\":\"Player\"}"))
                                .andExpect(status().isCreated())
                                .andReturn());

        // Not enrolled yet -> cannot record progress.
        mockMvc.perform(
                        auth(json(put("/api/progress/lessons/" + lesson1)), member)
                                .content("{\"completed\":true}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(
                        auth(json(post("/api/enrollments")), member)
                                .content(
                                        "{\"targetType\":\"COURSE\",\"targetId\":\"" + courseId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(auth(get("/api/content/" + lesson1 + "/playback"), member))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manifestUrl").isString());

        mockMvc.perform(auth(get("/api/courses/" + courseId + "/outline"), member))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(true))
                .andExpect(jsonPath("$.lessons[0].accessible").value(true))
                .andExpect(jsonPath("$.progress.totalLessons").value(2))
                .andExpect(jsonPath("$.progress.completedLessons").value(0))
                .andExpect(jsonPath("$.progress.nextLessonId").value(lesson1));

        mockMvc.perform(
                        auth(json(put("/api/progress/lessons/" + lesson1)), member)
                                .content("{\"completed\":true,\"lastPositionSeconds\":120}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true))
                .andExpect(jsonPath("$.course.percent").value(50))
                .andExpect(jsonPath("$.course.completed").value(false))
                .andExpect(jsonPath("$.course.nextLessonId").value(lesson2));

        mockMvc.perform(
                        auth(json(put("/api/progress/lessons/" + lesson2)), member)
                                .content("{\"completed\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course.percent").value(100))
                .andExpect(jsonPath("$.course.completed").value(true));

        mockMvc.perform(auth(get("/api/progress/courses"), member))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(courseId))
                .andExpect(jsonPath("$[0].completed").value(true));

        // Un-marking a lesson re-opens the course.
        mockMvc.perform(
                        auth(json(put("/api/progress/lessons/" + lesson2)), member)
                                .content("{\"completed\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course.completed").value(false))
                .andExpect(jsonPath("$.course.completedLessons").value(1));
    }

    @Test
    void progress_endpoints_require_authentication() throws Exception {
        mockMvc.perform(get("/api/progress/courses")).andExpect(status().isUnauthorized());
    }

    private String addLesson(String admin, String courseId, String title, int order)
            throws Exception {
        return field(
                mockMvc.perform(
                                auth(json(post("/api/content/courses/" + courseId)), admin)
                                        .content(
                                                "{\"title\":\""
                                                        + title
                                                        + "\",\"description\":\"Description "
                                                        + title
                                                        + "\",\"contentType\":\"VIDEO\","
                                                        + "\"sequenceOrder\":"
                                                        + order
                                                        + ",\"videoReferenceId\":\"vid-"
                                                        + order
                                                        + "\",\"durationSeconds\":300,"
                                                        + "\"accessType\":\"PRIVATE\"}"))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder b) {
        return b.contentType(MediaType.APPLICATION_JSON);
    }

    private static MockHttpServletRequestBuilder auth(MockHttpServletRequestBuilder b, String t) {
        return b.header("Authorization", "Bearer " + t);
    }

    private String token(MvcResult r) throws Exception {
        return field(r, "accessToken");
    }

    private String field(MvcResult r, String name) throws Exception {
        return objectMapper.readTree(r.getResponse().getContentAsString()).path(name).asText();
    }
}
