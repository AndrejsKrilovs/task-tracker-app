package krilovs.andrejs.app.service.user;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Блокирует вход после серии неудачных попыток: с одного адреса (перебор многих имён) и для одного имени (перебор пароля с разных адресов, порог
 * выше, чтобы чужие ошибки не блокировали пользователя слишком легко). Счётчики хранятся в памяти одного экземпляра; число ключей ограничено: сверх
 * лимита новые ключи не учитываются, чтобы поток запросов не раздувал память.
 */
@ApplicationScoped
public class LoginAttemptLimiter {
  static final int MAX_IP_FAILURES = 5;

  static final int MAX_USER_FAILURES = 10;

  static final int MAX_KEYS = 1_000;

  static final Duration WINDOW = Duration.ofMinutes(15);

  private final Counter byIp = new Counter(MAX_IP_FAILURES);

  private final Counter byUsername = new Counter(MAX_USER_FAILURES);

  public boolean isBlocked(String ip, String username, Instant now) {
    return byIp.isBlocked(ip, now) || byUsername.isBlocked(username, now);
  }

  public void recordFailure(String ip, String username, Instant now) {
    byIp.recordFailure(ip, now);
    byUsername.recordFailure(username, now);
  }

  public void reset(String ip, String username) {
    byIp.reset(ip);
    byUsername.reset(username);
  }

  private static final class Counter {
    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    private final int maxFailures;

    Counter(int maxFailures) {
      this.maxFailures = maxFailures;
    }

    boolean isBlocked(String key, Instant now) {
      var current = attempts.get(key);
      return current != null && current.isActive(now) && current.failures() >= maxFailures;
    }

    void recordFailure(String key, Instant now) {
      attempts.values().removeIf(current -> !current.isActive(now));
      if (attempts.size() < MAX_KEYS || attempts.containsKey(key)) {
        attempts.merge(key, new Attempts(1, now), (old, fresh) -> new Attempts(old.failures() + 1, old.since()));
      }
    }

    void reset(String key) {
      attempts.remove(key);
    }
  }

  private record Attempts(int failures, Instant since) {
    boolean isActive(Instant now) {
      return since.plus(WINDOW).isAfter(now);
    }
  }
}
