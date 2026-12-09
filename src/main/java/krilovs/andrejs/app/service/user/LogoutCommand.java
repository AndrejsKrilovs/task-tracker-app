package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Instant;
import krilovs.andrejs.app.repository.RevokedTokenRepository;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Slf4j
@RequestScoped
public class LogoutCommand implements ServiceCommand<JsonWebToken, Void> {
  @Inject RevokedTokenRepository revokedTokenRepository;

  @Inject UserRepository userRepository;

  @Override
  @Transactional
  public Void execute(JsonWebToken jwt) {
    log.info("Revoking token of user {}", jwt.getName());
    revokedTokenRepository.revoke(jwt.getTokenID(), Instant.ofEpochSecond(jwt.getExpirationTime()));
    userRepository.touchUpdatedAt(jwt.getName());
    return null;
  }
}
