package krilovs.andrejs.app.service;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.repository.RevokedTokenRepository;
import org.eclipse.microprofile.jwt.JsonWebToken;

/** После проверки подписи отклоняет токены, отозванные через /logout. */
@ApplicationScoped
public class RevokedTokenAugmentor implements SecurityIdentityAugmentor {
  @Inject RevokedTokenRepository revokedTokenRepository;

  @Override
  public Uni<SecurityIdentity> augment(
      SecurityIdentity identity, AuthenticationRequestContext context) {
    if (identity.getPrincipal() instanceof JsonWebToken jwt) {
      return context.runBlocking(() -> {
        if (revokedTokenRepository.isRevoked(jwt.getTokenID())) {
          throw new AuthenticationFailedException("Token has been revoked");
        }
        return identity;
      });
    }
    return Uni.createFrom().item(identity);
  }
}
