package krilovs.andrejs.app.service.user;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class LoginAttemptLimiterTest {
  static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

  LoginAttemptLimiter limiter = new LoginAttemptLimiter();

  @Test
  void shouldBlockAddressAfterMaxFailuresWhateverTheNames() {
    for (var i = 1; i < LoginAttemptLimiter.MAX_IP_FAILURES; i++) {
      limiter.recordFailure("10.0.0.1", "name-" + i, NOW);
    }
    Assertions.assertFalse(limiter.isBlocked("10.0.0.1", "next", NOW));

    limiter.recordFailure("10.0.0.1", "last", NOW);
    Assertions.assertTrue(limiter.isBlocked("10.0.0.1", "next", NOW));
    Assertions.assertFalse(limiter.isBlocked("10.0.0.2", "next", NOW));
  }

  @Test
  void shouldBlockUsernameFailingFromManyAddresses() {
    for (var i = 1; i < LoginAttemptLimiter.MAX_USER_FAILURES; i++) {
      limiter.recordFailure("10.0.0." + i, "victim", NOW);
    }
    Assertions.assertFalse(limiter.isBlocked("10.0.1.1", "victim", NOW));

    limiter.recordFailure("10.0.0.99", "victim", NOW);
    Assertions.assertTrue(limiter.isBlocked("10.0.1.1", "victim", NOW));
    Assertions.assertFalse(limiter.isBlocked("10.0.1.1", "other", NOW));
  }

  @Test
  void shouldForgetFailuresAfterWindowOrReset() {
    for (var i = 0; i < LoginAttemptLimiter.MAX_IP_FAILURES; i++) {
      limiter.recordFailure("10.0.0.1", "user", NOW);
    }
    Assertions.assertFalse(limiter.isBlocked("10.0.0.1", "user", NOW.plus(LoginAttemptLimiter.WINDOW)));

    limiter.reset("10.0.0.1", "user");
    Assertions.assertFalse(limiter.isBlocked("10.0.0.1", "user", NOW));
  }

  @Test
  void shouldDropStaleAttemptsOfOthers() {
    for (var i = 0; i < LoginAttemptLimiter.MAX_IP_FAILURES; i++) {
      limiter.recordFailure("10.0.0.3", "old", NOW);
    }

    limiter.recordFailure("10.0.0.1", "user", NOW.plus(LoginAttemptLimiter.WINDOW));

    Assertions.assertFalse(limiter.isBlocked("10.0.0.3", "old", NOW));
  }

  @Test
  void shouldIgnoreNewKeysWhenFull() {
    for (var i = 0; i < LoginAttemptLimiter.MAX_KEYS; i++) {
      limiter.recordFailure("ip-" + i, "name-" + i, NOW);
    }

    for (var i = 0; i < LoginAttemptLimiter.MAX_IP_FAILURES; i++) {
      limiter.recordFailure("new", "newcomer", NOW);
      limiter.recordFailure("ip-0", "name-0", NOW);
    }

    Assertions.assertFalse(limiter.isBlocked("new", "newcomer", NOW));
    Assertions.assertTrue(limiter.isBlocked("ip-0", "fresh", NOW));
  }
}
