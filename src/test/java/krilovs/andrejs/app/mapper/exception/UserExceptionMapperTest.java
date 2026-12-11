package krilovs.andrejs.app.mapper.exception;

import java.net.URI;
import java.util.stream.Stream;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import krilovs.andrejs.app.dto.ExceptionResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserExceptionMapperTest {

  @InjectMocks
  UserExceptionMapper mapper;

  @Mock
  UriInfo uriInfo;

  @ParameterizedTest
  @MethodSource("exceptions")
  void shouldMapUserExceptionToStatus(UserException exception, Response.Status expected) {
    Mockito.when(uriInfo.getAbsolutePath()).thenReturn(URI.create("http://localhost/api/path"));

    try (var response = mapper.toResponse(exception)) {
      var body = (ExceptionResponse) response.getEntity();
      Assertions.assertEquals(expected.getStatusCode(), response.getStatus());
      Assertions.assertEquals(expected, body.status());
      Assertions.assertEquals("/api/path", body.path());
      Assertions.assertEquals("message", body.message());
    }
  }

  static Stream<Arguments> exceptions() {
    return Stream.of(
      Arguments.of(new UserAuthenticationException("message"), Response.Status.UNAUTHORIZED),
      Arguments.of(new UserForbiddenException("message"), Response.Status.FORBIDDEN),
      Arguments.of(new UserNotFoundException("message"), Response.Status.NOT_FOUND),
      Arguments.of(new TooManyAttemptsException("message"), Response.Status.TOO_MANY_REQUESTS),
      Arguments.of(new UserAlreadyExistsException("message"), Response.Status.CONFLICT)
    );
  }
}
