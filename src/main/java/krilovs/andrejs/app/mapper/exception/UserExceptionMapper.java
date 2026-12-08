package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;
import krilovs.andrejs.app.dto.ExceptionResponse;
import krilovs.andrejs.app.service.user.UserAuthenticationException;
import krilovs.andrejs.app.service.user.UserException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@Provider
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserExceptionMapper implements ExceptionMapper<UserException> {
  @Context UriInfo uriInfo;

  @Override
  public Response toResponse(UserException exception) {
    var status =
        exception instanceof UserAuthenticationException
            ? Response.Status.UNAUTHORIZED
            : Response.Status.CONFLICT;
    var exceptionResponse =
        new ExceptionResponse(
            status,
            LocalDateTime.now(),
            uriInfo.getAbsolutePath().getPath(),
            exception.getMessage());

    return Response.status(status).entity(exceptionResponse).build();
  }
}
