package krilovs.andrejs.app.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;

import org.eclipse.microprofile.jwt.JsonWebToken;

import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.service.task.TaskWorkflow;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

class TokenServiceTest {

  TokenService tokenService = new TokenService();

  @BeforeEach
  void setUp() {
    tokenService.taskWorkflow = new TaskWorkflow();
  }

  // Токен подписывается тестовым приватным ключом из src/test/resources
  @BeforeAll
  static void useTestSigningKey() {
    System.setProperty("smallrye.jwt.sign.key.location", "privateKey.pem");
  }

  @AfterAll
  static void clearSigningKey() {
    System.clearProperty("smallrye.jwt.sign.key.location");
  }

  @Test
  void shouldPutUserDataIntoToken() {
    var user = new User();
    user.setUsername("username");
    user.setRole(UserRole.PRODUCT_OWNER);
    user.setCreatedAt(Instant.ofEpochSecond(1_700_000_000L));

    var payload = payloadOf(tokenService.generateAuthToken(user));
    Assertions.assertTrue(payload.contains("\"sub\":\"username\""));
    Assertions.assertTrue(payload.contains("\"groups\":[\"PRODUCT_OWNER\"]"));
    Assertions.assertTrue(payload.contains("\"created_at\":1700000000"));
  }

  @Test
  void shouldSkipMissingClaims() {
    var user = new User();
    user.setUsername("username");

    var payload = payloadOf(tokenService.generateAuthToken(user));
    Assertions.assertFalse(payload.contains("PRODUCT_OWNER"));
    Assertions.assertFalse(payload.contains("\"created_at\""));
  }

  @Test
  void shouldBuildUserFromTokenClaims() {
    var jwt = Mockito.mock(JsonWebToken.class);
    Mockito.when(jwt.getName()).thenReturn("username");
    Mockito.when(jwt.getGroups()).thenReturn(Set.of("PRODUCT_OWNER"));
    // дата приходит из токена JSON-числом (epoch seconds), а не Instant
    Mockito.when(jwt.getClaim("created_at")).thenReturn(1_700_000_000L);

    var response = tokenService.fromToken(jwt);
    Assertions.assertEquals("username", response.username());
    Assertions.assertEquals(UserRole.PRODUCT_OWNER, response.role());
    Assertions.assertEquals(Instant.ofEpochSecond(1_700_000_000L), response.createdAt());
    Assertions.assertEquals(TaskStatus.values().length, response.availableStatuses().size());
    Assertions.assertTrue(response.canManageUsers());
    Assertions.assertTrue(response.canCreateTask());
    Assertions.assertTrue(response.canDeleteUsers());
  }

  @ParameterizedTest
  @CsvSource(
    nullValues = "null",
    value = {
        "null,false",
        "PRODUCT_OWNER,true",
        "BUSINESS_ANALYST,true",
        "SCRUM_MASTER,true",
        "SOFTWARE_DEVELOPER,false",
        "QA_SPECIALIST,false"}
  )
  void shouldDefineAccessByRole(UserRole role, Boolean isManager) {
    var jwt = Mockito.mock(JsonWebToken.class);
    Mockito.when(jwt.getGroups()).thenReturn(role == null ? Set.of() : Set.of(role.name()));

    var response = tokenService.fromToken(jwt);
    Assertions.assertEquals(role, response.role());
    Assertions.assertEquals(isManager, response.canManageUsers());
    Assertions.assertEquals(isManager, response.canCreateTask());
    Assertions.assertEquals(role == UserRole.PRODUCT_OWNER, response.canDeleteUsers());
    Assertions.assertEquals(role == null, response.availableStatuses().isEmpty());
  }

  private static String payloadOf(String token) {
    return new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
  }
}
