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
public class LoginCommand implements ServiceCommand<LoginCommand.Input, String> {

  public record Input(String ip, UserLoginRequest request) {
  }

  @Inject
  UserRepository userRepository;

  @Inject
  PasswordService passwordService;

  @Inject
  TokenService tokenService;

  @Inject
  LoginAttemptLimiter limiter;

  @Override
  public String execute(Input input) {
    log.info("Verifying username and password");
    var now = Instant.now();
    var request = input.request();
    if (limiter.isBlocked(input.ip(), request.username(), now)) {
      log.warn("Too many failed login attempts from {}", input.ip());
      throw new TooManyAttemptsException("Too many failed attempts, try again later");
    }
    return userRepository
      .findByUsername(request.username())
      .filter(user -> passwordService.verifyPassword(request.password(), user.getPassword()))
      .map(tokenService::generateAuthToken)
      .map(token -> {
        limiter.reset(input.ip(), request.username());
        return token;
      })
      .orElseThrow(() -> {
        limiter.recordFailure(input.ip(), request.username(), now);
        log.warn("User not found. Incorrect credentials");
        return new UserAuthenticationException("Incorrect credentials");
      });
  }
}
