package krilovs.andrejs.app.mapper.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Map;
import java.util.Set;
import krilovs.andrejs.app.dto.ExceptionResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ValidationExceptionMapperTest {
  @InjectMocks ValidationExceptionMapper mapper;

  @Mock UriInfo uriInfo;

  @Test
  void shouldMapViolationsToBadRequestWithMessagePerProperty() {
    Mockito.when(uriInfo.getAbsolutePath()).thenReturn(URI.create("http://localhost/api/path"));

    try (var response =
        mapper.toResponse(
            new ConstraintViolationException(
                Set.of(violation("title", "Title is required"), violation("status", "Invalid"))))) {
      var body = (ExceptionResponse) response.getEntity();
      Assertions.assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
      Assertions.assertEquals(Response.Status.BAD_REQUEST, body.status());
      Assertions.assertEquals("/api/path", body.path());
      Assertions.assertEquals(
          Map.of("title", "Title is required", "status", "Invalid"), body.message());
    }
  }

  private static ConstraintViolation<?> violation(String property, String message) {
    var path = Mockito.mock(Path.class);
    Mockito.when(path.toString()).thenReturn(property);
    var violation = Mockito.mock(ConstraintViolation.class);
    Mockito.when(violation.getPropertyPath()).thenReturn(path);
    Mockito.when(violation.getMessage()).thenReturn(message);
    return violation;
  }
}
