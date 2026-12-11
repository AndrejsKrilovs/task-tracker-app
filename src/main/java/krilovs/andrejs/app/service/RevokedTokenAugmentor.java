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
import lombok.extern.slf4j.Slf4j;

/** После проверки подписи отклоняет токены, отозванные через /logout. */
@Slf4j
@ApplicationScoped
public class RevokedTokenAugmentor implements SecurityIdentityAugmentor {

  @Inject
  RevokedTokenRepository revokedTokenRepository;

  @Inject
  RequestContextController requestContext;

  @Override
  public Uni<SecurityIdentity> augment(SecurityIdentity identity, AuthenticationRequestContext context) {
    if (identity.getPrincipal() instanceof JsonWebToken jwt) {
      return context.runBlocking(() -> {
        // аутентификация идёт до JAX-RS, поэтому контекст запроса для RequestScoped репозитория включаем сами
        var activated = requestContext.activate();
        try {
          if (revokedTokenRepository.isRevoked(jwt.getTokenID())) {
            log.warn("Token has been revoked");
            throw new AuthenticationFailedException("Token has been revoked");
          }
        }
        finally {
          if (activated) {
            requestContext.deactivate();
          }
        }
        log.info("Token is alive");
        return identity;
      });
    }
    return Uni.createFrom().item(identity);
  }
}
