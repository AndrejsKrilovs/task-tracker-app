package krilovs.andrejs.app.service.user;

import java.time.Instant;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.eclipse.microprofile.jwt.JsonWebToken;

import krilovs.andrejs.app.repository.RevokedTokenRepository;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class LogoutCommand implements ServiceCommand<JsonWebToken, Void> {

  @Inject
  RevokedTokenRepository revokedTokenRepository;

  @Inject
  UserRepository userRepository;

  @Override
  @Transactional
  public Void execute(JsonWebToken jwt) {
    log.info("Revoking token of user {}", jwt.getName());
    revokedTokenRepository.revoke(jwt.getTokenID(), Instant.ofEpochSecond(jwt.getExpirationTime()));
    log.info("Token revoked");
    log.info("Set last login to user {}", jwt.getName());
    userRepository.touchUpdatedAt(jwt.getName());
    log.info("User {} logged out", jwt.getName());
    return null;
  }
}
