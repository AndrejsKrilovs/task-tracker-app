package krilovs.andrejs.app.mapper.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import krilovs.andrejs.app.dto.ExceptionResponse;
import krilovs.andrejs.app.service.user.UserException;
import krilovs.andrejs.app.service.user.UserUnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserAndValidationExceptionMappersTest {
  static final String PATH = "/api/v1/task-tracker/users/register";

  @Mock
  UriInfo uriInfo;

  @InjectMocks
  UserExceptionMapper userExceptionMapper;

  @InjectMocks
  UserUnauthorizatedExceptionMapper unauthorizedExceptionMapper;

  @InjectMocks
  ValidationExceptionMapper validationExceptionMapper;

  @BeforeEach
  void setUp() {
    lenient().when(uriInfo.getAbsolutePath()).thenReturn(URI.create("http://localhost" + PATH));
  }

  @Test
  void shouldMapUserExceptionToConflict() {
    Response response = userExceptionMapper.toResponse(new UserException("already exists"));

    ExceptionResponse body = body(response, 409);
    assertEquals(Response.Status.CONFLICT, body.status());
    assertEquals("already exists", body.message());
    assertEquals(PATH, body.path());
    assertNotNull(body.timestamp());
  }

  @Test
  void shouldMapUnauthorizedExceptionToUnauthorized() {
    Response response = unauthorizedExceptionMapper.toResponse(new UserUnauthorizedException("not active"));

    ExceptionResponse body = body(response, 401);
    assertEquals(Response.Status.UNAUTHORIZED, body.status());
    assertEquals("not active", body.message());
    assertEquals(PATH, body.path());
  }

  @Test
  void shouldMapConstraintViolationsToBadRequest() {
    @SuppressWarnings("unchecked")
    ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
    Path propertyPath = mock(Path.class);
    when(propertyPath.toString()).thenReturn("registerUser.request.password");
    when(violation.getPropertyPath()).thenReturn(propertyPath);
    when(violation.getMessage()).thenReturn("Password is required");

    Response response = validationExceptionMapper.toResponse(new ConstraintViolationException(Set.of(violation)));

    ExceptionResponse body = body(response, 400);
    assertEquals(Response.Status.BAD_REQUEST, body.status());
    assertEquals(Map.of("registerUser.request.password", "Password is required"), body.message());
    assertEquals(PATH, body.path());
  }

  private static ExceptionResponse body(Response response, int expectedStatus) {
    assertEquals(expectedStatus, response.getStatus());
    return assertInstanceOf(ExceptionResponse.class, response.getEntity());
  }
}
