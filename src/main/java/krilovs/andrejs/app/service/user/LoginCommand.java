package krilovs.andrejs.app.service.user;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.Claims;

import java.util.Set;

@Slf4j
@RequestScoped
public class LoginCommand implements ServiceCommand<UserLoginRequest, String> {
  @Inject
  UserRepository userRepository;

  @Inject
  PasswordService passwordService;

  @Override
  public String execute(UserLoginRequest input) {
    log.info("Verifying username and password");
    return userRepository.findByUsername(input.username())
            .filter(user -> passwordService.verifyPassword(input.password(), user.getPassword()))
            .map(this::generateAuthToken)
            .orElseThrow(() -> new UserAuthenticationException("Incorrect credentials"));
  }

  private String generateAuthToken(User user) {
    log.info("Generating jwt token");
    var claims = Jwt.claims()
      .issuer("task-tracker-app")
      .subject(user.getUsername())
      .groups(user.getRole() == null ? Set.of() : Set.of(user.getRole().name()));

    if (user.getEmail() != null) claims.claim(Claims.email, user.getEmail());
    if (user.getName() != null) claims.claim(Claims.given_name, user.getName());
    if (user.getSurname() != null) claims.claim(Claims.family_name, user.getSurname());

    return claims.sign();
  }
}
