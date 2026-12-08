package krilovs.andrejs.app.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.time.Instant;
import java.util.Set;

@Slf4j
@ApplicationScoped
public class TokenService {
  public String generateAuthToken(User user) {
    log.info("Generating jwt token");
    var claims = Jwt.claims()
      .issuer("task-tracker-app")
      .subject(user.getUsername())
      .groups(user.getRole() == null ? Set.of() : Set.of(user.getRole().name()));

    if (user.getEmail() != null) claims.claim(Claims.email, user.getEmail());
    if (user.getName() != null) claims.claim(Claims.given_name, user.getName());
    if (user.getSurname() != null) claims.claim(Claims.family_name, user.getSurname());
    if (user.getCreatedAt() != null) claims.claim("created_at", user.getCreatedAt().getEpochSecond());
    if (user.getUpdatedAt() != null) claims.claim("updated_at", user.getUpdatedAt().getEpochSecond());

    return claims.sign();
  }

  public UserResponse fromToken(JsonWebToken jwt) {
    var role = jwt.getGroups().stream().findFirst().map(UserRole::valueOf).orElse(null);
    return new UserResponse(
      jwt.getName(),
      jwt.getClaim(Claims.email.name()),
      role,
      jwt.getClaim(Claims.given_name.name()),
      jwt.getClaim(Claims.family_name.name()),
      instantClaim(jwt, "created_at"),
      instantClaim(jwt, "updated_at")
    );
  }

  private static Instant instantClaim(JsonWebToken jwt, String name) {
    var value = jwt.getClaim(name);
    return value == null ? null : Instant.ofEpochSecond(Long.parseLong(value.toString()));
  }
}
