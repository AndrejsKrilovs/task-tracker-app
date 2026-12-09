package krilovs.andrejs.app.controller.user;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.controller.UserFacade;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.service.PasswordService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(UserFacade.class)
class UserDeleteTest {
  @Inject EntityManager entityManager;

  @Inject PasswordService passwordService;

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
  void shouldDeleteUserAndReturnNoContent() {
    var token = loginAs("owner");

    delete(token, "dev").statusCode(204);
    RestAssured.given()
        .cookie("auth_token", token)
        .get()
        .then()
        .body("username", Matchers.contains("owner"));
  }

  @Test
  void shouldReturnForbiddenWhenNonManagerDeletesUser() {
    delete(loginAs("dev"), "owner").statusCode(403);
  }

  @Test
  void shouldReturnNotFoundForUnknownUser() {
    delete(loginAs("owner"), "ghost").statusCode(404);
  }

  @Test
  void shouldReturnConflictWhenUserHasTasks() {
    var token = loginAs("owner");
    QuarkusTransaction.requiringNew()
        .run(
            () ->
                entityManager
                    .createNativeStatement(
                        """
                        insert into test.task_table (tt_title, tt_status, tt_created_by, tt_created_at, tt_updated_at)
                        values ('task', 'COMPLETED', 'dev', now(), now())
                        """)
                    .execute());

    delete(token, "dev").statusCode(409);
  }

  private ValidatableResponse delete(String token, String username) {
    return RestAssured.given().cookie("auth_token", token).delete("/" + username).then();
  }

  private String loginAs(String username) {
    return RestAssured.given()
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
