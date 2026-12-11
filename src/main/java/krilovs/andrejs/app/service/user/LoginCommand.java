package krilovs.andrejs.app.service.user;

import java.time.Instant;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.mapper.exception.TooManyAttemptsException;
import krilovs.andrejs.app.mapper.exception.UserAuthenticationException;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.ServiceCommand;
import krilovs.andrejs.app.service.TokenService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class LoginCommand implements ServiceCommand<UserLoginRequest, String> {

  @Inject
  UserRepository userRepository;

  @Inject
  PasswordService passwordService;

  @Inject
  TokenService tokenService;

  @Inject
  LoginAttemptLimiter limiter;

  @Override
  public String execute(UserLoginRequest input) {
    log.info("Verifying username and password");
    var now = Instant.now();
    if (limiter.isBlocked(input.username(), now)) {
      log.warn("Too many failed login attempts for user {}", input.username());
      throw new TooManyAttemptsException("Too many failed attempts, try again later");
    }
    return userRepository
      .findByUsername(input.username())
      .filter(user -> passwordService.verifyPassword(input.password(), user.getPassword()))
      .map(tokenService::generateAuthToken)
      .map(token -> {
        limiter.reset(input.username());
        return token;
      })
      .orElseThrow(() -> {
        limiter.recordFailure(input.username(), now);
        log.warn("User not found. Incorrect credentials");
        return new UserAuthenticationException("Incorrect credentials");
      });
  }
}
