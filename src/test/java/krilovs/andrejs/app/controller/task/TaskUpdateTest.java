package krilovs.andrejs.app.controller.task;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import krilovs.andrejs.app.controller.TaskFacade;
import krilovs.andrejs.app.dto.TaskUpdateRequest;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.service.PasswordService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(TaskFacade.class)
class TaskUpdateTest {

  static final String USERS = "/api/v1/task-tracker/users";

  @Inject
  EntityManager entityManager;

  @Inject
  PasswordService passwordService;

  Long taskId;

  @BeforeEach
  @Transactional
  void setUp() {
    clean();
    insertUser("owner", "PRODUCT_OWNER");
    insertUser("dev", "SOFTWARE_DEVELOPER");
    entityManager.createNativeStatement("""
      insert into test.task_table
        (tt_title, tt_description, tt_status, tt_created_by, tt_created_at, tt_updated_at, tt_version)
      values ('Title', 'Details', 'READY_FOR_DEVELOPMENT', 'owner', now(), now(), 0)
      """).execute();
    taskId = entityManager.createQuery("select max(t.id) from Task t", Long.class).getSingleResult();
  }

  @AfterEach
  @Transactional
  void tearDown() {
    clean();
  }

  @Test
  @Transactional
  void shouldUpdateTask() {
    update(
      "owner",
      taskId,
      new TaskUpdateRequest(
        TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, 0L, "New title", "New details", "dev"
      )
    ).statusCode(204);

    var row = entityManager
      .createQuery(
        "select t.title, t.description, t.status, t.assignedTo.username from Task t where" + " t.id = :id",
        Object[].class
      )
      .setParameter("id", taskId)
      .getSingleResult();
    Assertions.assertArrayEquals(new Object[]{"New title", "New details", TaskStatus.IN_DEVELOPMENT, "dev"}, row);
  }

  @Test
  @Transactional
  void shouldClearDescriptionAndAssignee() {
    var assign = new TaskUpdateRequest(
      TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, 0L, null, "Details", "dev"
    );
    update("owner", taskId, assign).statusCode(204);

    var clear = new TaskUpdateRequest(TaskStatus.IN_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, 1L, null, null, null);
    update("owner", taskId, clear).statusCode(204);
  }

  @Test
  void shouldReturnBadRequestWithoutStatus() {
    update("owner", taskId, request(null)).statusCode(400);
  }

  @Test
  void shouldReturnUnauthorized() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request(TaskStatus.IN_DEVELOPMENT))
      .put("/" + taskId)
      .then()
      .statusCode(401);
  }

  @Test
  void shouldReturnForbiddenForTransitionOutsideWorkflow() {
    update("dev", taskId, request(TaskStatus.COMPLETED)).statusCode(403);
  }

  @Test
  void shouldReturnNotFoundForUnknownTask() {
    update("owner", taskId + 1000, request(TaskStatus.IN_DEVELOPMENT)).statusCode(404);
  }

  @Test
  void shouldReturnConflictForStaleVersion() {
    var stale = new TaskUpdateRequest(
      TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, 5L, null, null, null
    );
    update("owner", taskId, stale).statusCode(409);
  }

  private TaskUpdateRequest request(TaskStatus status) {
    return new TaskUpdateRequest(TaskStatus.READY_FOR_DEVELOPMENT, status, 0L, null, null, null);
  }

  private ValidatableResponse update(String username, Long id, TaskUpdateRequest body) {
    return RestAssured.given()
      .cookie("auth_token", loginAs(username))
      .contentType(ContentType.JSON)
      .body(body)
      .put("/" + id)
      .then();
  }

  private String loginAs(String username) {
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
      values ('%s', '%s', '%s', now(), now())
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
