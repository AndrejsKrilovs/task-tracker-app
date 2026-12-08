package krilovs.andrejs.app.service;

import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

class TokenServiceTest {
  TokenService tokenService = new TokenService();

  User user;

  // Токен подписывается тестовым приватным ключом из src/test/resources
  @BeforeAll
  static void useTestSigningKey() {
    System.setProperty("smallrye.jwt.sign.key.location", "privateKey.pem");
  }

  @AfterAll
  static void clearSigningKey() {
    System.clearProperty("smallrye.jwt.sign.key.location");
  }

  @BeforeEach
  void setUp() {
    user = new User();
    user.setUsername("username");
    user.setRole(UserRole.PRODUCT_OWNER);
    user.setEmail("some@test.email");
    user.setName("John");
    user.setSurname("Doe");
  }

  @Test
  void shouldPutUserDataAndRoleIntoToken() {
    var payload = payloadOf(tokenService.generateAuthToken(user));
    Assertions.assertTrue(payload.contains("\"iss\":\"task-tracker-app\""));
    Assertions.assertTrue(payload.contains("\"sub\":\"username\""));
    Assertions.assertTrue(payload.contains("\"groups\":[\"PRODUCT_OWNER\"]"));
    Assertions.assertTrue(payload.contains("\"email\":\"some@test.email\""));
    Assertions.assertTrue(payload.contains("\"given_name\":\"John\""));
    Assertions.assertTrue(payload.contains("\"family_name\":\"Doe\""));
  }

  @Test
  void shouldSkipRoleAndMissingClaims() {
    user.setRole(null);
    user.setEmail(null);
    user.setName(null);
    user.setSurname(null);

    var payload = payloadOf(tokenService.generateAuthToken(user));
    Arrays.stream(UserRole.values()).forEach(role -> Assertions.assertFalse(payload.contains(role.name())));
    Assertions.assertFalse(payload.contains("\"email\""));
    Assertions.assertFalse(payload.contains("\"given_name\""));
    Assertions.assertFalse(payload.contains("\"family_name\""));
  }

  private static String payloadOf(String token) {
    var parts = token.split("\\.");
    Assertions.assertEquals(3, parts.length);
    return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
  }
}
