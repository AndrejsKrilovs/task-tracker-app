package krilovs.andrejs.app.service;

import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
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

    putIfPresent(claims, Claims.email.name(), user.getEmail());
    putIfPresent(claims, Claims.given_name.name(), user.getName());
    putIfPresent(claims, Claims.family_name.name(), user.getSurname());
    putIfPresent(claims, "created_at", user.getCreatedAt());
    putIfPresent(claims, "updated_at", user.getUpdatedAt());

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

    // claim(name, null) падает с NullPointerException: пустые значения в токен не пишем
    private static void putIfPresent(JwtClaimsBuilder claims, String name, Object value) {
        if (value != null) claims.claim(name, value);
    }

  private static Instant instantClaim(JsonWebToken jwt, String name) {
    var value = jwt.getClaim(name);
    return value == null ? null : Instant.ofEpochSecond(Long.parseLong(value.toString()));
  }
}
