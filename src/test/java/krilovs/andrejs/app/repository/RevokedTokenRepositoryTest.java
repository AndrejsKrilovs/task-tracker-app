package krilovs.andrejs.app.repository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.junit.QuarkusTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class RevokedTokenRepositoryTest {

  @Inject
  RevokedTokenRepository repository;

  @Inject
  EntityManager entityManager;

  @BeforeEach
  @AfterEach
  @Transactional
  void clean() {
    entityManager.createNativeStatement("delete from test.revoked_token_table").execute();
  }

  @Test
  void shouldSeeTokenRevokedRightAfterRevoke() {
    Assertions.assertFalse(repository.isRevoked("jti"));

    repository.revoke("jti", Instant.now().plus(1, ChronoUnit.HOURS));

    Assertions.assertTrue(repository.isRevoked("jti"));
  }

  @Test
  @Transactional
  void shouldDeleteOnlyExpiredTokens() {
    repository.revoke("expired", Instant.now().minus(1, ChronoUnit.HOURS));
    repository.revoke("active", Instant.now().plus(1, ChronoUnit.HOURS));

    repository.deleteExpired();

    var left = entityManager.createQuery("select r.jti from RevokedToken r", String.class).getResultList();
    Assertions.assertEquals(List.of("active"), left);
  }
}
