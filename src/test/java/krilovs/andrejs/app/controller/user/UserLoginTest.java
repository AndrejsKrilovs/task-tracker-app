package krilovs.andrejs.app.controller.user;

import java.util.Map;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import krilovs.andrejs.app.controller.UserFacade;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.user.LoginAttemptLimiter;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@QuarkusTest
@TestHTTPEndpoint(UserFacade.class)
class UserLoginTest {

  @Inject
  EntityManager entityManager;

  @Inject
  PasswordService passwordService;

  @Inject
  LoginAttemptLimiter limiter;

  @BeforeEach
  @Transactional
  void setUp() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
    var sql = """
      insert into test.user_table (ut_username, ut_password, ut_created_at, ut_updated_at)
      values ('username', '%s', now(), now())
      """.formatted(passwordService.hashPassword("password"));
    entityManager.createNativeStatement(sql).execute();
  }

  @AfterEach
  @Transactional
  void tearDown() {
    // блокировка идёт по адресу, а все тесты ходят с localhost: снимаем её, чтобы не мешать остальным
    limiter.reset("127.0.0.1", "locked");
    limiter.reset("0:0:0:0:0:0:0:1", "locked");
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  @Test
  void shouldLoginAndSetAuthCookie() {
    var request = new UserLoginRequest("username", "password");

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/login")
      .then()
      .statusCode(204)
      .cookie("auth_token", Matchers.notNullValue())
      .header("Set-Cookie", Matchers.containsString("HttpOnly"))
      .header("Set-Cookie", Matchers.containsString("SameSite=Strict"));
  }

  @Test
  void shouldReturnBadRequestWhenCredentialsAreMissing() {
    var request = new UserLoginRequest(null, null);

    var errorMap = Map.of(
      "authenticateUser.request.username",
      "Username is required",
      "authenticateUser.request.password",
      "Password is required"
    );

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/login")
      .then()
      .statusCode(400)
      .body("status", Matchers.equalTo("Bad Request"))
      .body("path", Matchers.equalTo("/api/v1/task-tracker/users/login"))
      .body("message", Matchers.is(errorMap));
  }

  @ParameterizedTest
  @CsvSource({"31,1", "1,73"})
  void shouldReturnBadRequestForTooLongCredentials(Integer usernameLength, Integer passwordLength) {
    var request = new UserLoginRequest("u".repeat(usernameLength), "p".repeat(passwordLength));
    RestAssured.given().contentType(ContentType.JSON).body(request).post("/login").then().statusCode(400);
  }

  @Test
  void shouldReturnUnauthorizedForWrongPassword() {
    var request = new UserLoginRequest("username", "wrong-pass");

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/login")
      .then()
      .statusCode(401)
      .body("status", Matchers.equalTo("Unauthorized"))
      .body("message", Matchers.equalTo("Incorrect credentials"));
  }

  @Test
  void shouldReturnTooManyRequestsAfterFailedAttempts() {
    var request = new UserLoginRequest("locked", "wrong-pass");
    for (var i = 0; i < 5; i++) {
      RestAssured.given().contentType(ContentType.JSON).body(request).post("/login").then().statusCode(401);
    }

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .post("/login")
      .then()
      .statusCode(429)
      .body("status", Matchers.equalTo("Too Many Requests"));
  }
}
