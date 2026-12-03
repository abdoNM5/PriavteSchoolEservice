package ma.ecole.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.ecole.api.dto.CreateGradeRequest;
import ma.ecole.api.material.CourseMaterial;
import ma.ecole.api.material.CourseMaterialRepository;
import ma.ecole.api.notification.NotificationOutboxPublisher;
import ma.ecole.api.notification.ParentNotificationListener;
import ma.ecole.api.repository.NotificationOutboxRepository;
import ma.ecole.api.repository.UserRepository;
import ma.ecole.api.service.NotificationService;
import ma.ecole.api.service.TeacherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PriavteSchoolEserviceApplicationTests {
    private static final String PREFIX = "/api/v1";
    private static final String USER_PASSWORD = "test-user-password";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private NotificationService notifications;
    @Autowired private NotificationOutboxRepository outbox;
    @Autowired private TeacherService teacherService;
    @Autowired private UserRepository users;
    @Autowired private TransactionTemplate transaction;
    @MockitoBean private CourseMaterialRepository materials;

    @Test
    void authenticationRequiresValidCredentialsAndToken() throws Exception {
        mvc.perform(get(PREFIX + "/auth/me")).andExpect(status().isUnauthorized());
        getAs("/auth/me", "invalid-token").andExpect(status().isUnauthorized());
        postJson("/auth/login", null, Map.of("email", "admin@example.test", "password", "wrong-password"))
                .andExpect(status().isUnauthorized());
        String admin = login("admin@example.test", "test-admin-setup");
        getAs("/auth/me", admin).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void schoolWorkflowEnforcesRoleAndRecordAccessAndDeliversNotifications() throws Exception {
        String admin = login("admin@example.test", "test-admin-setup");
        long classroom = create("/admin/classrooms", admin, Map.of("name", "Class A", "gradeLevel", "Year 1"));
        long otherClassroom = create("/admin/classrooms", admin, Map.of("name", "Class B", "gradeLevel", "Year 1"));
        long teacherId = create("/admin/teachers", admin,
                account("teacher@example.test", "subjectSpecialty", "Math"));
        long parentId = create("/admin/parents", admin,
                account("parent@example.test", "phoneNumber", "0600000000"));
        long otherParentId = create("/admin/parents", admin,
                account("other-parent@example.test", "phoneNumber", "0600000001"));
        long studentId = create("/admin/students", admin,
                account("student@example.test", "studentNumber", "S-1"));
        link(admin, "/admin/classrooms/" + classroom + "/teachers/" + teacherId);
        link(admin, "/admin/students/" + studentId + "/classroom/" + classroom);
        link(admin, "/admin/students/" + studentId + "/parent/" + parentId);

        String teacher = login("teacher@example.test", USER_PASSWORD);
        String parent = login("parent@example.test", USER_PASSWORD);
        String otherParent = login("other-parent@example.test", USER_PASSWORD);
        String student = login("student@example.test", USER_PASSWORD);
        assertThat(users.findByEmail("teacher@example.test").orElseThrow().getPassword())
                .isNotEqualTo(USER_PASSWORD);

        getAs("/admin/students", admin).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].classroomName").value("Class A"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
        getAs("/admin/stats", teacher).andExpect(status().isForbidden());
        getAs("/teacher/classrooms/" + classroom + "/students", teacher)
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].studentNumber").value("S-1"));
        getAs("/teacher/classrooms/" + otherClassroom + "/students", teacher)
                .andExpect(status().isForbidden());
        getAs("/teacher/classrooms", student).andExpect(status().isForbidden());

        long courseId = create("/teacher/courses", teacher, Map.of("title", "Algebra", "classroomId", classroom));
        given(materials.save(any(CourseMaterial.class))).willAnswer(call -> {
            CourseMaterial document = call.getArgument(0);
            given(materials.findById(document.courseId())).willReturn(Optional.of(document));
            return document;
        });
        String teacherMaterial = "/teacher/courses/" + courseId + "/material";
        mvc.perform(put(PREFIX + teacherMaterial).header("Authorization", "Bearer " + teacher)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sections\":[{\"heading\":\"Lesson\",\"body\":\"Solve for x\"}]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.sections[0].heading").value("Lesson"));
        String studentMaterial = "/student/courses/" + courseId + "/material";
        getAs(studentMaterial, student).andExpect(status().isOk())
                .andExpect(jsonPath("$.sections[0].body").value("Solve for x"));

        String gradePath = "/teacher/students/" + studentId + "/grades";
        Map<String, Object> grade = Map.of("score", 17.5, "subject", "Math");
        postJson(gradePath, student, grade).andExpect(status().isForbidden());
        link(admin, "/admin/students/" + studentId + "/classroom/" + otherClassroom);
        getAs(studentMaterial, student).andExpect(status().isNotFound());
        postJson(gradePath, teacher, grade).andExpect(status().isForbidden());
        link(admin, "/admin/students/" + studentId + "/classroom/" + classroom);
        postJson(gradePath, teacher, grade).andExpect(status().isOk());
        postJson("/teacher/classrooms/" + classroom + "/assignments", teacher,
                Map.of("title", "Fractions", "dueDate", "2030-01-20T15:00:00")).andExpect(status().isOk());

        CreateGradeRequest rolledBackGrade = new CreateGradeRequest();
        rolledBackGrade.setScore(10.0);
        rolledBackGrade.setSubject("Rolled back");
        transaction.executeWithoutResult(state -> {
            teacherService.assignGrade(teacherId, studentId, rolledBackGrade);
            state.setRollbackOnly();
        });

        getAs("/student/grades", student).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].score").value(17.5));
        String childPath = "/parent/children/" + studentId;
        getAs(childPath + "/grades", parent).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Math"));
        getAs(childPath + "/grades", otherParent).andExpect(status().isNotFound());
        getAs(childPath + "/assignments", parent).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Fractions"));
        getAs("/student/assignments", student).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Fractions"));

        getAs("/parent/notifications", parent).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        var events = outbox.findTop20ByPublishedAtIsNullOrderByCreatedAtAscIdAsc();
        assertThat(events).hasSize(2);
        var publisher = createPublisherWithInitialFailure();
        publisher.publishPending();
        assertThat(outbox.findTop20ByPublishedAtIsNullOrderByCreatedAtAscIdAsc()).hasSize(2);
        publisher.publishPending();
        assertThat(outbox.findTop20ByPublishedAtIsNullOrderByCreatedAtAscIdAsc()).isEmpty();
        assertThat(outbox.findAll()).allSatisfy(event -> assertThat(event.getPublishedAt()).isBeforeOrEqualTo(Instant.now()));

        var listener = new ParentNotificationListener(json, notifications);
        for (var event : events) {
            listener.onMessage(event.getPayload());
            listener.onMessage(event.getPayload());
        }
        getAs("/parent/notifications", parent).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].kind", containsInAnyOrder("ASSIGNMENT_POSTED", "GRADE_POSTED")));
        getAs("/parent/notifications", otherParent).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        Map<String, Object> payment = Map.of("studentId", studentId, "month", "2030-01", "amount", "1250.75");
        postJson("/admin/payments", admin, payment).andExpect(status().isOk());
        postJson("/admin/payments", admin, payment).andExpect(status().isConflict());
        getAs("/parent/payments", parent).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].amount").value(1250.75)).andExpect(jsonPath("$[0].paid").value(true));
        getAs("/parent/payments", otherParent).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        link(admin, "/admin/students/" + studentId + "/parent/" + otherParentId);
        getAs("/parent/notifications", parent).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @SuppressWarnings("unchecked")
    private NotificationOutboxPublisher createPublisherWithInitialFailure() {
        KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
        given(kafka.send(anyString(), anyString(), anyString()))
                .willReturn(CompletableFuture.failedFuture(new IllegalStateException("Broker unavailable")))
                .willReturn(CompletableFuture.completedFuture(null));
        return new NotificationOutboxPublisher(outbox, kafka, "school.notifications.v1");
    }

    private String login(String email, String password) throws Exception {
        var result = postJson("/auth/login", null, Map.of("email", email, "password", password))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(result.getResponse().getContentAsByteArray()).get("token").asText();
    }

    private long create(String path, String token, Map<String, Object> payload) throws Exception {
        var result = postJson(path, token, payload).andExpect(status().isOk()).andReturn();
        return json.readTree(result.getResponse().getContentAsByteArray()).get("id").asLong();
    }

    private void link(String admin, String path) throws Exception {
        postJson(path, admin, Map.of()).andExpect(status().isOk());
    }

    private Map<String, Object> account(String email, String field, String value) {
        return Map.of("email", email, "password", USER_PASSWORD, "firstName", "Test", "lastName", "User", field, value);
    }

    private ResultActions getAs(String path, String token) throws Exception {
        return mvc.perform(get(PREFIX + path).header("Authorization", "Bearer " + token));
    }

    private ResultActions postJson(String path, String token, Object payload) throws Exception {
        var request = post(PREFIX + path).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(payload));
        if (token != null) request.header("Authorization", "Bearer " + token);
        return mvc.perform(request);
    }
}
