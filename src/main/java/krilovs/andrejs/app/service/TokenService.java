package krilovs.andrejs.app.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import krilovs.andrejs.app.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.Claims;

import java.util.Set;

@Slf4j
@ApplicationScoped
public class TokenService {
  public String generateAuthToken(User user) {
    log.info("Generating jwt token");
    var claims = Jwt.claims()
      .issuer("task-tracker-app")
      .subject(user.getUsername())
      // пока роль не назначена, групп нет: доступ по @RolesAllowed закрыт
      .groups(user.getRole() == null ? Set.of() : Set.of(user.getRole().name()));

    if (user.getEmail() != null) claims.claim(Claims.email, user.getEmail());
    if (user.getName() != null) claims.claim(Claims.given_name, user.getName());
    if (user.getSurname() != null) claims.claim(Claims.family_name, user.getSurname());

    return claims.sign();
  }
}
