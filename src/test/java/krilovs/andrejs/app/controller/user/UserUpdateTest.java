package krilovs.andrejs.app.controller.user;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.Map;
import krilovs.andrejs.app.controller.UserFacade;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.service.PasswordService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestHTTPEndpoint(UserFacade.class)
class UserUpdateTest {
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
  void shouldUpdateUser() {
    var token = loginAs("owner");

    patch(token, "dev", Map.of("email", "dev@test.email")).statusCode(204);

    RestAssured.given()
        .cookie("auth_token", token)
        .get()
        .then()
        .body("find { it.username == 'dev' }.email", Matchers.equalTo("dev@test.email"));
  }

  @Test
  void shouldReturnBadRequestForInvalidEmail() {
    patch(loginAs("owner"), "dev", Map.of("email", "not-an-email")).statusCode(400);
  }

  @Test
  void shouldReturnForbiddenWhenNonManagerEditsAnotherUser() {
    patch(loginAs("dev"), "owner", Map.of("email", "owner@test.email")).statusCode(403);
  }

  @Test
  void shouldReturnNotFoundForUnknownUser() {
    patch(loginAs("owner"), "ghost", Map.of("email", "ghost@test.email")).statusCode(404);
  }

  private ValidatableResponse patch(String token, String username, Map<String, String> body) {
    return RestAssured.given()
        .cookie("auth_token", token)
        .contentType(ContentType.JSON)
        .body(body)
        .patch("/" + username)
        .then();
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
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }
}
