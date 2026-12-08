package krilovs.andrejs.app.controller.task;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.dto.CreateUpdateTaskRequest;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

@QuarkusTest
class UpdateTaskTest {
  @Inject
  EntityManager entityManager;
  String jwtCookie;
  Long createdTaskId;
  Long createdTaskVersion;

  @BeforeEach
  @Transactional
  void setUp() {
    entityManager.createNativeStatement("delete from test.task_table").execute();
    entityManager.createNativeStatement("delete from test.user_table").execute();
    var user = new UserRegistrationRequest(
      "username", "hashedPwd", null);

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(user)
      .post("/api/v1/task-tracker/users/register")
      .then()
      .statusCode(201);

    var loginRequest = new UserLoginRequest("username", "hashedPwd");
    var loginResponse = RestAssured.given()
      .contentType(ContentType.JSON)
      .body(loginRequest)
      .when()
      .post("/api/v1/task-tracker/users/login")
      .then()
      .statusCode(200)
      .extract();

    jwtCookie = loginResponse.cookie("auth_token");
    var created = RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", jwtCookie)
      .body(new CreateUpdateTaskRequest(null, "title", "description", null, "username", null))
      .when()
      .post("/api/v1/task-tracker/tasks/create")
      .then()
      .statusCode(201)
      .extract()
      .body().jsonPath();
    createdTaskId = created.getLong("id");
    createdTaskVersion = created.getLong("version");
  }

  @AfterEach
  @Transactional
  void tearDown() {
    entityManager.createNativeStatement("delete from test.task_table").execute();
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  @Test
  void shouldUpdateTaskAndReturnAccepted() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", jwtCookie)
      .body(
        new CreateUpdateTaskRequest(
          createdTaskId,
          "Updated title",
          "Updated description",
          TaskStatus.IN_DEVELOPMENT,
          "username",
          "username",
          createdTaskVersion
        )
      )
      .when()
      .put("/api/v1/task-tracker/tasks/update")
      .then()
      .statusCode(202)
      .body("id", Matchers.is(createdTaskId.intValue()))
      .body("title", Matchers.equalTo("Updated title"))
      .body("description", Matchers.equalTo("Updated description"))
      .body("status", Matchers.equalTo("IN_DEVELOPMENT"))
      .body("modifiedAt", Matchers.notNullValue(LocalDateTime.class))
      .body("assignTo", Matchers.equalTo("username"));
  }

  @Test
  void shouldReturnNotFoundForMissingTask() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", jwtCookie)
      .body(new CreateUpdateTaskRequest(987654L, "Updated title", null, null, "username", null, 0L))
      .when()
      .put("/api/v1/task-tracker/tasks/update")
      .then()
      .statusCode(404)
      .body("status", Matchers.equalTo("NOT_FOUND"));
  }

  @Test
  void shouldReturnConflictForOutdatedVersion() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", jwtCookie)
      .body(new CreateUpdateTaskRequest(createdTaskId, "Updated title", null, null, "username", null, 999L))
      .when()
      .put("/api/v1/task-tracker/tasks/update")
      .then()
      .statusCode(409)
      .body("status", Matchers.equalTo("CONFLICT"));
  }
}
