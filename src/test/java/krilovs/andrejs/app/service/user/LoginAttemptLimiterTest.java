package krilovs.andrejs.app.service.user;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class LoginAttemptLimiterTest {
  static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

  LoginAttemptLimiter limiter = new LoginAttemptLimiter();

  @Test
  void shouldBlockAfterMaxFailures() {
    for (var i = 1; i < LoginAttemptLimiter.MAX_FAILURES; i++) {
      limiter.recordFailure("user", NOW);
    }
    Assertions.assertFalse(limiter.isBlocked("user", NOW));

    limiter.recordFailure("user", NOW);
    Assertions.assertTrue(limiter.isBlocked("user", NOW));
    Assertions.assertFalse(limiter.isBlocked("other", NOW));
  }

  @Test
  void shouldForgetFailuresAfterWindowOrReset() {
    for (var i = 0; i < LoginAttemptLimiter.MAX_FAILURES; i++) {
      limiter.recordFailure("user", NOW);
    }
    Assertions.assertFalse(limiter.isBlocked("user", NOW.plus(LoginAttemptLimiter.WINDOW)));

    limiter.reset("user");
    Assertions.assertFalse(limiter.isBlocked("user", NOW));
  }

  @Test
  void shouldDropStaleAttemptsOfOtherUsers() {
    for (var i = 0; i < LoginAttemptLimiter.MAX_FAILURES; i++) {
      limiter.recordFailure("old", NOW);
    }

    limiter.recordFailure("user", NOW.plus(LoginAttemptLimiter.WINDOW));

    Assertions.assertFalse(limiter.isBlocked("old", NOW));
  }
}
