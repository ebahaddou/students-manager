package com.vinsguru.students;

import static org.assertj.core.api.Assertions.assertThat;

import com.vinsguru.students.dto.StudentRequest;
import com.vinsguru.students.dto.StudentResponse;
import com.vinsguru.students.repository.StudentRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private StudentRepository repository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        // Server runs in a separate thread, so @Transactional rollback would not apply; clean explicitly.
        repository.deleteAll();
        client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultStatusHandler(status -> true, (req, res) -> { })
                .build();
    }

    private ResponseEntity<StudentResponse> create(StudentRequest request) {
        return client.post().uri("/api/students").body(request).retrieve().toEntity(StudentResponse.class);
    }

    @Test
    @DisplayName("Should create a student and return 201")
    void shouldCreateStudent() {
        ResponseEntity<StudentResponse> response = create(new StudentRequest("Alice", 20, "10A"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isNotNull();
        assertThat(response.getBody().name()).isEqualTo("Alice");
        assertThat(response.getBody().studentClass()).isEqualTo("10A");
    }

    @Test
    @DisplayName("Should return all students")
    void shouldReturnAllStudents() {
        create(new StudentRequest("Alice", 20, "10A"));
        create(new StudentRequest("Bob", 21, "10B"));

        List<StudentResponse> body = client.get().uri("/api/students").retrieve()
                .body(new ParameterizedTypeReference<>() { });

        assertThat(body).extracting(StudentResponse::name).containsExactlyInAnyOrder("Alice", "Bob");
    }

    @Test
    @DisplayName("Should return a student by id")
    void shouldReturnStudentById() {
        StudentResponse created = create(new StudentRequest("Alice", 20, "10A")).getBody();

        ResponseEntity<StudentResponse> response = client.get().uri("/api/students/{id}", created.id())
                .retrieve().toEntity(StudentResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(created);
    }

    @Test
    @DisplayName("Should update an existing student")
    void shouldUpdateStudent() {
        StudentResponse created = create(new StudentRequest("Alice", 20, "10A")).getBody();

        ResponseEntity<StudentResponse> response = client.put().uri("/api/students/{id}", created.id())
                .body(new StudentRequest("Alicia", 21, "11A")).retrieve().toEntity(StudentResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(new StudentResponse(created.id(), "Alicia", 21, "11A"));
    }

    @Test
    @DisplayName("Should delete a student and return 204")
    void shouldDeleteStudent() {
        StudentResponse created = create(new StudentRequest("Alice", 20, "10A")).getBody();

        ResponseEntity<Void> deleted = client.delete().uri("/api/students/{id}", created.id())
                .retrieve().toBodilessEntity();
        ResponseEntity<ProblemDetail> after = client.get().uri("/api/students/{id}", created.id())
                .retrieve().toEntity(ProblemDetail.class);

        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(after.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when student does not exist")
    void shouldReturn404WhenNotFound() {
        ResponseEntity<ProblemDetail> response = client.get().uri("/api/students/{id}", 9999)
                .retrieve().toEntity(ProblemDetail.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(404);
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail when request is invalid")
    void shouldReturn400WhenInvalid() {
        ResponseEntity<ProblemDetail> response = client.post().uri("/api/students")
                .body(new StudentRequest(" ", 0, "")).retrieve().toEntity(ProblemDetail.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(400);
    }
}
