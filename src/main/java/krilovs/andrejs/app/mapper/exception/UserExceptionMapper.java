package krilovs.andrejs.app.mapper.exception;

import java.time.LocalDateTime;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import krilovs.andrejs.app.dto.ExceptionResponse;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@Provider
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserExceptionMapper implements ExceptionMapper<UserException> {

  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(UserException exception) {
    var status = switch (exception) {
      case UserAuthenticationException _ -> Response.Status.UNAUTHORIZED;
      case UserForbiddenException _ -> Response.Status.FORBIDDEN;
      case UserNotFoundException _ -> Response.Status.NOT_FOUND;
      case TooManyAttemptsException _ -> Response.Status.TOO_MANY_REQUESTS;
      default -> Response.Status.CONFLICT;
    };
    var exceptionResponse = new ExceptionResponse(
      status, LocalDateTime.now(), uriInfo.getAbsolutePath().getPath(), exception.getMessage()
    );

    return Response.status(status).entity(exceptionResponse).build();
  }
}
