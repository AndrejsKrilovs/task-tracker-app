package krilovs.andrejs.app.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.RequestContextController;
import jakarta.inject.Inject;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;

import org.eclipse.microprofile.jwt.JsonWebToken;

import io.smallrye.mutiny.Uni;
import krilovs.andrejs.app.repository.RevokedTokenRepository;
import krilovs.andrejs.app.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

/** После проверки подписи отклоняет токены, отозванные через /logout, и токены с устаревшей ролью. */
@Slf4j
@ApplicationScoped
public class RevokedTokenAugmentor implements SecurityIdentityAugmentor {

  @Inject
  RevokedTokenRepository revokedTokenRepository;

  @Inject
  UserRepository userRepository;

  @Inject
  RequestContextController requestContext;

  @Override
  public Uni<SecurityIdentity> augment(SecurityIdentity identity, AuthenticationRequestContext context) {
    if (identity.getPrincipal() instanceof JsonWebToken jwt) {
      return context.runBlocking(() -> {
        // аутентификация идёт до JAX-RS, поэтому контекст запроса для RequestScoped репозитория включаем сами
        var activated = requestContext.activate();
        try {
          log.info("Checking if users token is valid");
          if (revokedTokenRepository.isRevoked(jwt.getTokenID())) {
            log.warn("Token has been revoked");
            throw new AuthenticationFailedException("Token has been revoked");
          }
          log.info("Token is valid");

          // роль в токене - снимок на момент входа: удалённый пользователь и сменённая роль требуют нового входа
          var account = userRepository.findAccount(jwt.getName());
          log.info("Checking if users is active");
          if (account.isEmpty() || account.get().role() != TokenService.roleOf(jwt)) {
            log.warn("Token no longer matches the user");
            throw new AuthenticationFailedException("Token no longer matches the user");
          }
          log.info("User is alive");
        }
        finally {
          if (activated) {
            requestContext.deactivate();
          }
        }
        return identity;
      });
    }
    return Uni.createFrom().item(identity);
  }
}
