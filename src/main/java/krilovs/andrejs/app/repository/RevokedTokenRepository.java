package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.time.Instant;
import krilovs.andrejs.app.entity.RevokedToken;

/** ApplicationScoped: используется и из SecurityIdentityAugmentor, где нет запроса. */
@ApplicationScoped
public class RevokedTokenRepository {
  @Inject EntityManager entityManager;

  @Transactional
  public boolean isRevoked(String jti) {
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
