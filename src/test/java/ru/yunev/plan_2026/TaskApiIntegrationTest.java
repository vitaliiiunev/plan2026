package ru.yunev.plan_2026;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import ru.yunev.plan_2026.dto.TaskCreateRequest;
import ru.yunev.plan_2026.dto.TaskResponse;
import ru.yunev.plan_2026.model.TaskStatus;

import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.http.*;


@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TaskApiIntegrationTest {

    private static final String TG_HEADER = "X-Telegram-Id";
    private static final Long TG_ID = 111L;

    @Autowired
    TestRestTemplate rest;


    @Test
    void create_then_getById_returnsSameData() {


        // 1) create
        TaskCreateRequest req = new TaskCreateRequest();
        req.setTitle("Integration test task");
        req.setDescription("create -> getById");
        req.setStatus(TaskStatus.NEW);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
        headers.add(TG_HEADER, TG_ID.toString());

        HttpEntity<TaskCreateRequest> createEntity = new HttpEntity<>(req, headers);

        ResponseEntity<TaskResponse> createdResp =
                rest.postForEntity("/tasks", createEntity, TaskResponse.class);

        assertThat(createdResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        TaskResponse created = createdResp.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotNull();
        assertThat(created.getTitle()).isEqualTo("Integration test task");
        assertThat(created.getStatus()).isEqualTo(TaskStatus.NEW);

        // 2) getById
        HttpEntity<Void> getEntity = new HttpEntity<>(headers);

        ResponseEntity<TaskResponse> getResp =
                rest.exchange("/tasks/" + created.getId(), HttpMethod.GET, getEntity, TaskResponse.class);

        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        TaskResponse fetched = getResp.getBody();
        assertThat(fetched).isNotNull();
        assertThat(fetched.getId()).isEqualTo(created.getId());
        assertThat(fetched.getTitle()).isEqualTo(created.getTitle());
        assertThat(fetched.getDescription()).isEqualTo(created.getDescription());
        assertThat(fetched.getStatus()).isEqualTo(created.getStatus());

    }
}
