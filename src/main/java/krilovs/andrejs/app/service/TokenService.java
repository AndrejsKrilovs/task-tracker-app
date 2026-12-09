package krilovs.andrejs.app.service;

import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Slf4j
@ApplicationScoped
public class TokenService {
  private static final Map<UserRole, List<TaskStatus>> ROLE_STATUSES =
      Map.of(
          UserRole.PRODUCT_OWNER, List.of(TaskStatus.values()),
          UserRole.SCRUM_MASTER, List.of(TaskStatus.values()),
          UserRole.BUSINESS_ANALYST,
              List.of(TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.COMPLETED),
          UserRole.SOFTWARE_DEVELOPER,
              List.of(
                  TaskStatus.READY_FOR_DEVELOPMENT,
                  TaskStatus.IN_DEVELOPMENT,
                  TaskStatus.CODE_REVIEW,
                  TaskStatus.REOPEN),
          UserRole.QA_SPECIALIST,
              List.of(TaskStatus.READY_FOR_TEST, TaskStatus.IN_TESTING, TaskStatus.COMPLETED));

  public String generateAuthToken(User user) {
    log.info("Generating jwt token");
    var claims =
        Jwt.claims()
            .issuer("task-tracker-app")
            .subject(user.getUsername())
            .claim(Claims.jti.name(), UUID.randomUUID().toString())
            .groups(user.getRole() == null ? Set.of() : Set.of(user.getRole().name()));

    putIfPresent(claims, Claims.email.name(), user.getEmail());
    putIfPresent(claims, Claims.given_name.name(), user.getName());
    putIfPresent(claims, Claims.family_name.name(), user.getSurname());
    putIfPresent(claims, "created_at", user.getCreatedAt());
    putIfPresent(claims, "updated_at", user.getUpdatedAt());

    return claims.sign();
  }

  public UserResponse fromToken(JsonWebToken jwt) {
    var role = roleOf(jwt);
    log.info("User {} successfully logged in", jwt.getName());
    return new UserResponse(
        jwt.getName(),
        jwt.getClaim(Claims.email.name()),
        role,
        jwt.getClaim(Claims.given_name.name()),
        jwt.getClaim(Claims.family_name.name()),
        instantClaim(jwt, "created_at"),
        instantClaim(jwt, "updated_at"),
        role == null ? null : ROLE_STATUSES.getOrDefault(role, List.of()),
        role != null && role.canManageUsers(),
        role != null && role.canCreateTasks());
  }

  public static UserRole roleOf(JsonWebToken jwt) {
    return jwt.getGroups().stream().findFirst().map(UserRole::valueOf).orElse(null);
  }

  // claim(name, null) падает с NullPointerException: пустые значения в токен не пишем
  private static void putIfPresent(JwtClaimsBuilder claims, String name, Object value) {
    if (value != null) claims.claim(name, value);
  }

  private static Instant instantClaim(JsonWebToken jwt, String name) {
    var value = jwt.getClaim(name);
    return value == null ? null : Instant.ofEpochSecond(Long.parseLong(value.toString()));
  }
}
