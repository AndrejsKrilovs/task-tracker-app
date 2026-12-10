package krilovs.andrejs.app.controller.task;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.controller.TaskFacade;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.service.PasswordService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(TaskFacade.class)
class TaskAssigneesTest {
  static final String USERS = "/api/v1/task-tracker/users";

  @Inject EntityManager entityManager;

  @Inject PasswordService passwordService;

  @BeforeEach
  @Transactional
  void setUp() {
    clean();
    insertUser("owner", "'PRODUCT_OWNER'");
    insertUser("dev", "'SOFTWARE_DEVELOPER'");
    insertUser("qa", "'QA_SPECIALIST'");
    insertUser("norole", "null");
  }

  @AfterEach
  @Transactional
  void tearDown() {
    clean();
  }

  @Test
  void shouldReturnUsersWorkingWithStatus() {
    list("owner").statusCode(200).body("username", Matchers.containsInAnyOrder("owner", "qa"));
  }

  @Test
  void shouldReturnBadRequestWithoutStatus() {
    RestAssured.given()
        .cookie("auth_token", loginAs("owner"))
        .get("/assignees")
        .then()
        .statusCode(400);
  }

  @Test
  void shouldReturnUnauthorized() {
    RestAssured.given().queryParam("status", "IN_TESTING").get("/assignees").then().statusCode(401);
  }

  @Test
  void shouldReturnUsersForDeveloper() {
    list("dev").statusCode(200);
  }

  @Test
  void shouldReturnForbiddenForUserWithoutRole() {
    list("norole").statusCode(403);
  }

  private ValidatableResponse list(String username) {
    return RestAssured.given()
        .cookie("auth_token", loginAs(username))
        .queryParam("status", "IN_TESTING")
        .get("/assignees")
        .then();
  }

  private String loginAs(String username) {
    // @TestHTTPEndpoint задаёт basePath /tasks, поэтому для логина он переопределяется
    return RestAssured.given()
        .basePath(USERS)
        .contentType(ContentType.JSON)
        .body(new UserLoginRequest(username, "password"))
        .post("/login")
        .then()
        .statusCode(204)
        .extract()
        .cookie("auth_token");
  }

  private void insertUser(String username, String role) {
    var sql =
        """
        insert into test.user_table (ut_username, ut_password, ut_role, ut_created_at, ut_updated_at)
        values ('%s', '%s', %s, now(), now())
        """
            .formatted(username, passwordService.hashPassword("password"), role);
    entityManager.createNativeStatement(sql).execute();
  }

  private void clean() {
    entityManager.createNativeStatement("delete from test.revoked_token_table").execute();
    entityManager.createNativeStatement("delete from test.task_table").execute();
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }
}
