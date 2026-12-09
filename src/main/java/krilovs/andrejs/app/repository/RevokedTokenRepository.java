package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.time.Instant;
import krilovs.andrejs.app.entity.RevokedToken;
import lombok.extern.slf4j.Slf4j;

/** ApplicationScoped: используется и из SecurityIdentityAugmentor, где нет запроса. */
@Slf4j
@ApplicationScoped
public class RevokedTokenRepository {
  @Inject EntityManager entityManager;

  public boolean isRevoked(String jti) {
    log.info("Checking if users token is valid");
    return entityManager.find(RevokedToken.class, jti) != null;
  }

  @Transactional
  public void revoke(String jti, Instant expiresAt) {
    var revoked = new RevokedToken();
    revoked.setJti(jti);
    revoked.setExpiresAt(expiresAt);
    entityManager.persist(revoked);
  }
}
