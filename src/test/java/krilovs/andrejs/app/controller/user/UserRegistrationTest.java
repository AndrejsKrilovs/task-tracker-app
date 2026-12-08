package krilovs.andrejs.app.controller.user;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.controller.UserFacade;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

@QuarkusTest
@TestHTTPEndpoint(UserFacade.class)
class UserRegistrationTest {
  @Inject
  EntityManager entityManager;

  @BeforeEach
  @Transactional
  void setUp() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
    String sql = "insert into test.user_table (ut_username, ut_password, ut_created_at, ut_updated_at) "
      + "values ('username', 'hashedPwd', now(), now())";
    entityManager.createNativeStatement(sql).execute();
  }

  @AfterEach
  @Transactional
  void tearDown() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  @Test
  void shouldRegisterNewUserAndReturnCreated() {
    var request = new UserRegistrationRequest(
      "test-user", "TestPass", "test-user@email.com", "John", "Doe");

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/register")
      .then()
      .statusCode(201)
      .body("username", Matchers.equalTo("test-user"))
      .body("email", Matchers.equalTo("test-user@email.com"))
      .body("name", Matchers.equalTo("John"))
      .body("surname", Matchers.equalTo("Doe"))
      .body("role", Matchers.nullValue())
      .body("createdAt", Matchers.notNullValue());
  }

  @Test
  void shouldNotRegisterNewUserAndReturnBadRequest() {
    var request = new UserRegistrationRequest(
      null, null, null, null, null
    );

    Map<String, String> errorMap = Map.of(
      "registerUser.request.username", "Username is required",
      "registerUser.request.password", "Password is required"
    );

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/register")
      .then()
      .statusCode(400)
      .body("status", Matchers.equalTo("Bad Request"))
      .body("timestamp", Matchers.notNullValue())
      .body("path", Matchers.equalTo("/api/v1/task-tracker/users/register"))
      .body("message", Matchers.is(errorMap));
  }

  @Test
  void shouldReturnBadRequestWhenBodyIsMissing() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .when()
      .post("/register")
      .then()
      .statusCode(400)
      .body("message", Matchers.is(Map.of("registerUser.request", "Request body is required")));
  }

  @Test
  void shouldNotRegisterDuplicateUserAndReturnConflict() {
    var request = new UserRegistrationRequest(
      "username", "hashedPwd", null, null, null);

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/register")
      .then()
      .statusCode(409)
      .body("status", Matchers.equalTo("Conflict"))
      .body("timestamp", Matchers.notNullValue())
      .body("path", Matchers.equalTo("/api/v1/task-tracker/users/register"))
      .body("message", Matchers.equalTo("User with username 'username' already exists"));
  }
}