package krilovs.andrejs.app.controller.task;

import java.util.HashMap;
import java.util.Map;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import krilovs.andrejs.app.controller.TaskFacade;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.service.PasswordService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@QuarkusTest
@TestHTTPEndpoint(TaskFacade.class)
class TaskCreateTest {

  static final String USERS = "/api/v1/task-tracker/users";

  @Inject
  EntityManager entityManager;

  @Inject
  PasswordService passwordService;

  @BeforeEach
  @Transactional
  void setUp() {
    clean();
    insertUser("owner", "'PRODUCT_OWNER'");
    insertUser("dev", "'SOFTWARE_DEVELOPER'");
  }

  @AfterEach
  @Transactional
  void tearDown() {
    clean();
  }

  @Test
  void shouldCreateTask() {
    create(loginAs("owner"), Map.of("title", "Title", "assignedTo", "dev")).statusCode(201)
      .body("status", Matchers.equalTo("READY_FOR_DEVELOPMENT"))
      .body("createdBy", Matchers.equalTo("owner"))
      .body("assignedTo.username", Matchers.equalTo("dev"));
  }

  @Test
  void shouldReturnBadRequestForBlankTitle() {
    create(loginAs("owner"), Map.of("title", " ")).statusCode(400);
  }

  @ParameterizedTest
  @ValueSource(strings = {"title", "description", "assignedTo"})
  void shouldReturnBadRequestForMarkup(String field) {
    var body = new HashMap<>(Map.of("title", "Title"));
    body.put(field, "<script>alert(1)</script>");
    create(loginAs("owner"), body).statusCode(400);
  }

  @Test
  void shouldReturnUnauthorized() {
    RestAssured.given().contentType(ContentType.JSON).body(Map.of("title", "Title")).post().then().statusCode(401);
  }

  @Test
  void shouldReturnForbiddenForDeveloper() {
    create(loginAs("dev"), Map.of("title", "Title")).statusCode(403);
  }

  @Test
  void shouldReturnNotFoundForUnknownAssignee() {
    create(loginAs("owner"), Map.of("title", "Title", "assignedTo", "ghost")).statusCode(404);
  }

  private ValidatableResponse create(String token, Map<String, String> body) {
    return RestAssured.given().cookie("auth_token", token).contentType(ContentType.JSON).body(body).post().then();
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
    var sql = """
      insert into test.user_table (ut_username, ut_password, ut_role, ut_created_at, ut_updated_at)
      values ('%s', '%s', %s, now(), now())
      """.formatted(username, passwordService.hashPassword("password"), role);
    entityManager.createNativeStatement(sql).execute();
  }

  private void clean() {
    entityManager.createNativeStatement("delete from test.revoked_token_table").execute();
    entityManager.createNativeStatement("delete from test.task_history_table").execute();
    entityManager.createNativeStatement("delete from test.task_table").execute();
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }
}
