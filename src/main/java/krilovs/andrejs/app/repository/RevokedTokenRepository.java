package krilovs.andrejs.app.repository;

import java.time.Instant;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheKey;
import io.quarkus.cache.CacheResult;
import io.quarkus.scheduler.Scheduled;

import krilovs.andrejs.app.entity.RevokedToken;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class RevokedTokenRepository {

  @Inject
  EntityManager entityManager;

  @CacheResult(cacheName = "revoked-tokens")
  public boolean isRevoked(String jti) {
    log.info("Checking if users token is valid");
    return entityManager.find(RevokedToken.class, jti) != null;
  }

  @Transactional
  @CacheInvalidate(cacheName = "revoked-tokens")
  public void revoke(@CacheKey String jti, Instant expiresAt) {
    var revoked = new RevokedToken();
    revoked.setJti(jti);
    revoked.setExpiresAt(expiresAt);
    entityManager.persist(revoked);
  }

  /** Просроченные токены всё равно отклоняются по сроку, поэтому их записи раз в час удаляются. */
  @Scheduled(every = "1h")
  @Transactional
  void deleteExpired() {
    var deleted = entityManager.createStatement("delete from RevokedToken where expiresAt < :now")
      .setParameter("now", Instant.now())
      .execute();
    log.info("Deleted {} expired revoked tokens", deleted);
  }
}
