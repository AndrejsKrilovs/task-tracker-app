package krilovs.andrejs.app.service;

import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.config.ConfigConstants;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.service.task.TaskWorkflow;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.Set;

@Slf4j
@ApplicationScoped
public class JwtService {
  public static final String CLAIM_GIVEN_NAME = "given_name";
  public static final String CLAIM_FAMILY_NAME = "family_name";
  public static final String CLAIM_EMAIL = "email";
  public static final String CLAIM_TASK_STATUSES = "task_statuses";

  @Inject
  JsonWebToken jsonWebToken;

  public Set<String> getGroups() {
    return jsonWebToken.getGroups();
  }

  public String getEmail() {
    Object email = jsonWebToken.getClaim(CLAIM_EMAIL);
    return email == null ? null : email.toString();
  }

  /**
   * Role stored in the current token, or UNKNOWN when absent/unrecognised.
   */
  public UserRole getRole() {
    Set<String> groups = jsonWebToken.getGroups();
    if (groups == null) {
      return UserRole.UNKNOWN;
    }
    return groups.stream()
      .findFirst()
      .map(JwtService::parseRole)
      .orElse(UserRole.UNKNOWN);
  }

  /**
   * Builds a signed token carrying the user's identity (upn, name, email), role (groups)
   * and the task statuses ("task categories") this role can work with.
   * Claims are signed, not encrypted: do not put secrets in here.
   */
  public String generateToken(UserResponse user) {
    log.info("Generating jwt token");
    UserRole role = user.role() == null ? UserRole.UNKNOWN : user.role();

    JwtClaimsBuilder claims = Jwt.claims()
      .issuer(ConfigConstants.TASK_TRACKER_APP)
      .upn(user.username())
      .groups(role.name())
      .claim(
        CLAIM_TASK_STATUSES,
        TaskWorkflow.statusesFor(role).stream().map(Enum::name).toList()
      );
    if (user.name() != null) {
      claims.claim(CLAIM_GIVEN_NAME, user.name());
    }
    if (user.surname() != null) {
      claims.claim(CLAIM_FAMILY_NAME, user.surname());
    }
    if (user.email() != null) {
      claims.claim(CLAIM_EMAIL, user.email());
    }
    return claims.sign();
  }

  private static UserRole parseRole(String value) {
    try {
      return UserRole.valueOf(value);
    } catch (IllegalArgumentException e) {
      return UserRole.UNKNOWN;
    }
  }
}
