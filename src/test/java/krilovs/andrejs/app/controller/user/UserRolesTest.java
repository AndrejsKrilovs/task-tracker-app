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
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserRoleRequest;
import krilovs.andrejs.app.entity.UserRole;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * "username" is the configured bootstrap product owner (see application-test.properties),
 * "regular" registers like everybody else and starts without a role.
 */
@QuarkusTest
@TestHTTPEndpoint(UserFacade.class)
class UserRolesTest {
  @Inject
  EntityManager entityManager;

  String ownerCookie;
  String regularCookie;

  @BeforeEach
  @Transactional
  void setUp() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
    ownerCookie = registerAndLogin("username");
    regularCookie = registerAndLogin("regular");
  }

  @AfterEach
  @Transactional
  void tearDown() {
    entityManager.createNativeStatement("delete from test.user_profile_table").execute();
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  @Test
  void shouldRegisterWithoutRoleAndGiveNoTaskAccess() {
    RestAssured.given()
      .cookie("auth_token", regularCookie)
      .get("/me")
      .then()
      .statusCode(200)
      .body("role", Matchers.equalTo("UNKNOWN"));

    RestAssured.given()
      .cookie("auth_token", regularCookie)
      .basePath("/api/v1/task-tracker/tasks").get("/statuses")
      .then()
      .statusCode(403);
  }

  @Test
  void productOwnerShouldAssignRoleAndMeShouldRefreshToken() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", ownerCookie)
      .body(new UserRoleRequest(UserRole.SOFTWARE_DEVELOPER))
      .put("/regular/role")
      .then()
      .statusCode(200)
      .body("role", Matchers.equalTo("SOFTWARE_DEVELOPER"));

    // Old token still says UNKNOWN: /me notices the difference and issues a fresh cookie
    var me = RestAssured.given()
      .cookie("auth_token", regularCookie)
      .get("/me")
      .then()
      .statusCode(200)
      .body("role", Matchers.equalTo("SOFTWARE_DEVELOPER"))
      .extract();

    RestAssured.given()
      .cookie("auth_token", me.cookie("auth_token"))
      .basePath("/api/v1/task-tracker/tasks").get("/statuses")
      .then()
      .statusCode(200);
  }

  @Test
  void regularUserShouldNotAssignRolesOrListUsers() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", regularCookie)
      .body(new UserRoleRequest(UserRole.PRODUCT_OWNER))
      .put("/regular/role")
      .then()
      .statusCode(403);

    RestAssured.given().cookie("auth_token", regularCookie).get().then().statusCode(403);
  }

  @Test
  void productOwnerShouldNotChangeOwnRole() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", ownerCookie)
      .body(new UserRoleRequest(UserRole.QA_SPECIALIST))
      .put("/username/role")
      .then()
      .statusCode(403);
  }

  @Test
  void shouldReturnNotFoundForUnknownUser() {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .cookie("auth_token", ownerCookie)
      .body(new UserRoleRequest(UserRole.QA_SPECIALIST))
      .put("/nobody/role")
      .then()
      .statusCode(404);
  }

  @Test
  void productOwnerShouldListUsers() {
    RestAssured.given()
      .cookie("auth_token", ownerCookie)
      .get()
      .then()
      .statusCode(200)
      .body("users.username", Matchers.hasItems("username", "regular"));
  }

  @Test
  void tokenShouldCarryIdentityRoleAndTaskStatuses() {
    String payload = new String(
      Base64.getUrlDecoder().decode(ownerCookie.split("\\.")[1]),
      StandardCharsets.UTF_8
    );

    org.junit.jupiter.api.Assertions.assertTrue(payload.contains("\"upn\":\"username\""));
    org.junit.jupiter.api.Assertions.assertTrue(payload.contains("PRODUCT_OWNER"));
    org.junit.jupiter.api.Assertions.assertTrue(payload.contains("task_statuses"));
    org.junit.jupiter.api.Assertions.assertTrue(payload.contains("READY_FOR_DEVELOPMENT"));
  }

  private String registerAndLogin(String username) {
    RestAssured.given()
      .contentType(ContentType.JSON)
      .body(new UserRegistrationRequest(username, "hashedPwd", null))
      .post("/register")
      .then()
      .statusCode(201);

    return RestAssured.given()
      .contentType(ContentType.JSON)
      .body(new UserLoginRequest(username, "hashedPwd"))
      .post("/login")
      .then()
      .statusCode(200)
      .extract()
      .cookie("auth_token");
  }
}
