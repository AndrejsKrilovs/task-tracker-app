package krilovs.andrejs.app.config;

import jakarta.annotation.Priority;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import io.vertx.ext.web.RoutingContext;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window rate limit for /login and /register, keyed by client address.
 * Per-instance only: with several replicas the effective limit is multiplied by the replica count.
 * Behind a reverse proxy enable quarkus.http.proxy.proxy-address-forwarding so the real client IP is used.
 */
@Slf4j
@Provider
@Priority(2)
public class AuthRateLimitFilter implements ContainerRequestFilter {
  private static final Set<String> LIMITED_PATHS = Set.of(
    "api/v1/task-tracker/users/login",
    "api/v1/task-tracker/users/register"
  );

  private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

  @ConfigProperty(name = "app.rate-limit.auth.max-requests", defaultValue = "10")
  int maxRequests;

  @ConfigProperty(name = "app.rate-limit.auth.window-seconds", defaultValue = "60")
  long windowSeconds;

  @Inject
  RoutingContext routingContext;

  @Override
  public void filter(ContainerRequestContext requestContext) {
    String path = requestContext.getUriInfo().getPath();
    if (!"POST".equals(requestContext.getMethod()) || !LIMITED_PATHS.contains(stripSlashes(path))) {
      return;
    }

    var remote = routingContext.request().remoteAddress();
    String client = remote == null ? "unknown" : remote.host();
    if (!tryAcquire(client + ":" + stripSlashes(path), System.nanoTime())) {
      log.warn("Rate limit exceeded for '{}' on '{}'", client, path);
      requestContext.abortWith(
        Response.status(Response.Status.TOO_MANY_REQUESTS)
          .header("Retry-After", windowSeconds)
          .build()
      );
    }
  }

  boolean tryAcquire(String key, long nowNanos) {
    long windowNanos = Duration.ofSeconds(windowSeconds).toNanos();
    Deque<Long> window = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());
    synchronized (window) {
      while (!window.isEmpty() && nowNanos - window.peekFirst() > windowNanos) {
        window.pollFirst();
      }
      if (window.size() >= maxRequests) {
        return false;
      }
      window.addLast(nowNanos);
      return true;
    }
  }

  private static String stripSlashes(String path) {
    return path.replaceAll("^/+|/+$", "");
  }
}
