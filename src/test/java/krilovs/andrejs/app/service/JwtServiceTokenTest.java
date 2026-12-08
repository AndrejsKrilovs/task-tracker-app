package krilovs.andrejs.app.service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.UserRole;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Signing needs the test key pair and SmallRye configuration, hence a Quarkus test.
 */
@QuarkusTest
class JwtServiceTokenTest {
  @Inject
  JwtService jwtService;

  @Test
  void shouldIssueTokenWithUnknownRoleAndNoOptionalClaims() {
    var user = new UserResponse("bob", null, null, null, null, List.of(), null, null);

    var payload = payloadOf(jwtService.generateToken(user));

    assertTrue(payload.contains("\"upn\":\"bob\""));
    assertTrue(payload.contains("\"" + UserRole.UNKNOWN.name() + "\""));
    assertFalse(payload.contains(JwtService.CLAIM_GIVEN_NAME));
    assertFalse(payload.contains(JwtService.CLAIM_FAMILY_NAME));
    assertFalse(payload.contains(JwtService.CLAIM_EMAIL));
  }

  @Test
  void shouldIssueTokenWithIdentityClaimsAndTaskStatuses() {
    var user = new UserResponse(
      "bob", "bob@test.email", UserRole.SOFTWARE_DEVELOPER, null, null, List.of(), "Bobby", "Builder"
    );

    var payload = payloadOf(jwtService.generateToken(user));

    assertTrue(payload.contains("\"" + JwtService.CLAIM_GIVEN_NAME + "\":\"Bobby\""));
    assertTrue(payload.contains("\"" + JwtService.CLAIM_FAMILY_NAME + "\":\"Builder\""));
    assertTrue(payload.contains("\"" + JwtService.CLAIM_EMAIL + "\":\"bob@test.email\""));
    assertTrue(payload.contains("\"" + JwtService.CLAIM_TASK_STATUSES + "\""));
    assertTrue(payload.contains("SOFTWARE_DEVELOPER"));
  }

  private static String payloadOf(String token) {
    var parts = token.split("\\.");
    assertEquals(3, parts.length);
    return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
  }
}
