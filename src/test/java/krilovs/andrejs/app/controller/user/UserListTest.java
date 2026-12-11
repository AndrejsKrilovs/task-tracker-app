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
class UserListTest {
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
  void shouldReturnUsers() {
    RestAssured.given()
        .cookie("auth_token", loginAs())
        .when()
        .get()
        .then()
        .statusCode(200)
        .body("username", Matchers.containsInAnyOrder("owner", "dev"));
  }

  @Test
  void shouldReturnUnauthorized() {
    RestAssured.given()
        .when()
        .get()
        .then()
        .statusCode(401)
        .body("status", Matchers.equalTo("Unauthorized"));
  }

  private String loginAs() {
    return RestAssured.given()
        .contentType(ContentType.JSON)
        .body(new UserLoginRequest("owner", "password"))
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
