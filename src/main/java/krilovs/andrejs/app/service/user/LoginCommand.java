package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.mapper.exception.UserAuthenticationException;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.ServiceCommand;
import krilovs.andrejs.app.service.TokenService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class LoginCommand implements ServiceCommand<UserLoginRequest, String> {
  @Inject UserRepository userRepository;

  @Inject PasswordService passwordService;

  @Inject TokenService tokenService;

  @Override
  public String execute(UserLoginRequest input) {
    log.info("Verifying username and password");
    return userRepository
        .findByUsername(input.username())
        .filter(user -> passwordService.verifyPassword(input.password(), user.getPassword()))
        .map(tokenService::generateAuthToken)
        .orElseThrow(() -> {
          log.warn("User not found. Incorrect credentials");
          return new UserAuthenticationException("Incorrect credentials");
        });
  }
}
