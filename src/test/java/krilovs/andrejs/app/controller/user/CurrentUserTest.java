package krilovs.andrejs.app.controller.user;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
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
class CurrentUserTest {
  @Inject EntityManager entityManager;

  @Inject PasswordService passwordService;

  @BeforeEach
  @Transactional
  void setUp() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
    var sql =
        """
        insert into test.user_table (ut_username, ut_password, ut_email, ut_role, ut_created_at, ut_updated_at)
        values ('username', '%s', 'some@test.email', 'PRODUCT_OWNER', now(), now())
        """
            .formatted(passwordService.hashPassword("password"));
    entityManager.createNativeStatement(sql).execute();
  }

  @AfterEach
  @Transactional
  void tearDown() {
    entityManager.createNativeStatement("delete from test.revoked_token_table").execute();
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  @Test
  void shouldRejectTokenAfterLogout() {
    var token =
        RestAssured.given()
            .contentType(ContentType.JSON)
            .body(new UserLoginRequest("username", "password"))
            .post("/login")
            .then()
            .extract()
            .cookie("auth_token");

    RestAssured.given().cookie("auth_token", token).post("/logout").then().statusCode(204);
    RestAssured.given().cookie("auth_token", token).get("/me").then().statusCode(401);
  }

  @Test
  void shouldReturnCurrentUserFromAuthCookie() {
    var token =
        RestAssured.given()
            .contentType(ContentType.JSON)
            .body(new UserLoginRequest("username", "password"))
            .post("/login")
            .then()
            .statusCode(204)
            .extract()
            .cookie("auth_token");

    RestAssured.given()
        .cookie("auth_token", token)
        .when()
        .get("/me")
        .then()
        .statusCode(200)
        .body("username", Matchers.equalTo("username"))
        .body("email", Matchers.equalTo("some@test.email"))
        .body("role", Matchers.equalTo("PRODUCT_OWNER"))
        .body("createdAt", Matchers.notNullValue());
  }

  @Test
  void shouldReturnUnauthorizedForInvalidToken() {
    RestAssured.given()
        .cookie("auth_token", "not-a-jwt")
        .when()
        .get("/me")
        .then()
        .statusCode(401)
        .body("status", Matchers.equalTo("Unauthorized"))
        .body("path", Matchers.equalTo("/api/v1/task-tracker/users/me"))
        .body("message", Matchers.equalTo("Invalid or expired token"));
  }

  @Test
  void shouldReturnUnauthorizedWithoutCookie() {
    RestAssured.given()
        .when()
        .get("/me")
        .then()
        .statusCode(401)
        .body("status", Matchers.equalTo("Unauthorized"))
        .body("message", Matchers.equalTo("Authentication is required"));
  }
}
