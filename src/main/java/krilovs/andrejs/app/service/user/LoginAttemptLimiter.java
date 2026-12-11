package krilovs.andrejs.app.service.user;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

/** Блокирует вход по имени после серии неудачных попыток; счётчики хранятся в памяти одного экземпляра. */
@ApplicationScoped
public class LoginAttemptLimiter {
  static final int MAX_FAILURES = 5;

  static final Duration WINDOW = Duration.ofMinutes(15);

  private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

  public boolean isBlocked(String username, Instant now) {
    var current = attempts.get(username);
    return current != null && current.isActive(now) && current.failures() >= MAX_FAILURES;
  }

  public void recordFailure(String username, Instant now) {
    attempts.values().removeIf(current -> !current.isActive(now));
    attempts.merge(username, new Attempts(1, now), (old, fresh) -> new Attempts(old.failures() + 1, old.since()));
  }

  public void reset(String username) {
    attempts.remove(username);
  }

  private record Attempts(int failures, Instant since) {
    boolean isActive(Instant now) {
      return since.plus(WINDOW).isAfter(now);
    }
  }
}
