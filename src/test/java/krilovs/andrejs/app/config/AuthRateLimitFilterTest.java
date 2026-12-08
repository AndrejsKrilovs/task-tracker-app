package krilovs.andrejs.app.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthRateLimitFilterTest {

  private AuthRateLimitFilter filter(int max, long windowSeconds) {
    var filter = new AuthRateLimitFilter();
    filter.maxRequests = max;
    filter.windowSeconds = windowSeconds;
    return filter;
  }

  @Test
  void shouldRejectRequestsOverLimitWithinWindow() {
    var filter = filter(2, 60);

    assertTrue(filter.tryAcquire("a", 0));
    assertTrue(filter.tryAcquire("a", 1));
    assertFalse(filter.tryAcquire("a", 2));
  }

  @Test
  void shouldTrackClientsSeparately() {
    var filter = filter(1, 60);

    assertTrue(filter.tryAcquire("a", 0));
    assertTrue(filter.tryAcquire("b", 0));
  }

  @Test
  void shouldAllowAgainAfterWindowPasses() {
    var filter = filter(1, 1);

    assertTrue(filter.tryAcquire("a", 0));
    assertFalse(filter.tryAcquire("a", 1));
    assertTrue(filter.tryAcquire("a", 2_000_000_000L));
  }
}
