package krilovs.andrejs.app.controller.user;

import java.util.Map;
import java.util.stream.Stream;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import krilovs.andrejs.app.controller.UserFacade;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@QuarkusTest
@TestHTTPEndpoint(UserFacade.class)
class UserRegistrationTest {

  @Inject
  EntityManager entityManager;

  @BeforeEach
  @Transactional
  void setUp() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
    var sql = """
      insert into test.user_table (ut_username, ut_password, ut_created_at, ut_updated_at)
      values ('username', 'hashedPwd', now(), now())
      """;
    entityManager.createNativeStatement(sql).execute();
  }

  @AfterEach
  @Transactional
  void tearDown() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  @Test
  void shouldRegisterNewUserAndReturnCreated() {
    var request = new UserRegistrationRequest("test-user", "TestPass");

    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(request)
      .when()
      .post("/register")
      .then()
      .statusCode(201)
      .body("username", Matchers.equalTo("test-user"))
      .body("createdAt", Matchers.notNullValue());
  }

  @ParameterizedTest
  @MethodSource("invalidRequests")
  void shouldReturnBadRequest(UserRegistrationRequest request, Map<String, String> errors) {
    var specification = RestAssured.given().contentType(ContentType.JSON);
    if (request != null)
      specification.body(request);

    specification.when()
      .post("/register")
      .then()
      .statusCode(400)
      .body("status", Matchers.equalTo("Bad Request"))
      .body("timestamp", Matchers.notNullValue())
      .body("path", Matchers.equalTo("/api/v1/task-tracker/users/register"))
      .body("message", Matchers.is(errors));
  }

  @Test
  void shouldNotRegisterDuplicateUserAndReturnConflict() {
    var request = new UserRegistrationRequest("username", "hashedPwd");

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

  static Stream<Arguments> invalidRequests() {
    return Stream.of(
      Arguments.of(
        new UserRegistrationRequest(null, null),
        Map.of(
          "registerUser.request.username",
          "Username is required",
          "registerUser.request.password",
          "Password is required"
        )
      ),
      Arguments.of(null, Map.of("registerUser.request", "Request body is required")),
      // допустимы буквы, цифры, '_', '.', '-': разметка и пробелы отклоняются
      invalidUsername("<script>alert(1)</script>"),
      invalidUsername("bad name")
    );
  }

  private static Arguments invalidUsername(String username) {
    return Arguments.of(
      new UserRegistrationRequest(username, "password1"),
      Map.of("registerUser.request.username", "Username may contain only letters, digits, '_', '.', '-'")
    );
  }
}
