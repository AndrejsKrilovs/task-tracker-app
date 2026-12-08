package krilovs.andrejs.app.config;

import io.vertx.core.http.HttpServerRequest;
import io.vertx.core.net.SocketAddress;
import io.vertx.ext.web.RoutingContext;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Covers the request filter itself; the sliding window is tested in {@link AuthRateLimitFilterTest}.
 */
class AuthRateLimitFilterRequestTest {
  static final String LOGIN = "/api/v1/task-tracker/users/login";

  AuthRateLimitFilter filter;
  ContainerRequestContext context;
  UriInfo uriInfo;
  HttpServerRequest httpRequest;

  @BeforeEach
  void setUp() {
    filter = new AuthRateLimitFilter();
    filter.maxRequests = 1;
    filter.windowSeconds = 60;

    context = mock(ContainerRequestContext.class);
    uriInfo = mock(UriInfo.class);
    when(context.getUriInfo()).thenReturn(uriInfo);

    httpRequest = mock(HttpServerRequest.class);
    var routingContext = mock(RoutingContext.class);
    when(routingContext.request()).thenReturn(httpRequest);
    filter.routingContext = routingContext;
  }

  @Test
  void shouldIgnoreNonPostRequests() {
    request("GET", LOGIN);

    filter.filter(context);
    filter.filter(context);

    verify(context, never()).abortWith(any());
  }

  @Test
  void shouldIgnorePathsThatAreNotLimited() {
    request("POST", "/api/v1/task-tracker/tasks/create");

    filter.filter(context);
    filter.filter(context);

    verify(context, never()).abortWith(any());
  }

  @Test
  void shouldRejectSecondRequestFromSameClient() {
    clientAt("10.0.0.1");
    request("POST", LOGIN);

    filter.filter(context);
    filter.filter(context);

    var captor = ArgumentCaptor.forClass(Response.class);
    verify(context, times(1)).abortWith(captor.capture());
    assertEquals(429, captor.getValue().getStatus());
    assertEquals("60", captor.getValue().getHeaderString("Retry-After"));
  }

  @Test
  void shouldTreatTrailingSlashAsSamePath() {
    clientAt("10.0.0.1");
    request("POST", LOGIN);
    filter.filter(context);

    when(uriInfo.getPath()).thenReturn(LOGIN + "/");
    filter.filter(context);

    verify(context, times(1)).abortWith(any());
  }

  @Test
  void shouldLimitEachClientSeparately() {
    request("POST", LOGIN);
    clientAt("10.0.0.1");
    filter.filter(context);
    clientAt("10.0.0.2");
    filter.filter(context);

    verify(context, never()).abortWith(any());
  }

  @Test
  void shouldGroupRequestsWithoutRemoteAddressUnderUnknownClient() {
    when(httpRequest.remoteAddress()).thenReturn(null);
    request("POST", LOGIN);

    filter.filter(context);
    filter.filter(context);

    verify(context, times(1)).abortWith(any());
  }

  private void request(String method, String path) {
    when(context.getMethod()).thenReturn(method);
    when(uriInfo.getPath()).thenReturn(path);
  }

  private void clientAt(String host) {
    var address = mock(SocketAddress.class);
    when(address.host()).thenReturn(host);
    when(httpRequest.remoteAddress()).thenReturn(address);
  }
}
