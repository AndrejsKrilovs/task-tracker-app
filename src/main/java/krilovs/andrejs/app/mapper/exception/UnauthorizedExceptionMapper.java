package krilovs.andrejs.app.mapper.exception;

import io.quarkus.security.UnauthorizedException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;
import krilovs.andrejs.app.dto.ExceptionResponse;

/** Нет токена (cookie auth_token) на защищённом эндпоинте. */
@Provider
public class UnauthorizedExceptionMapper implements ExceptionMapper<UnauthorizedException> {
  @Context UriInfo uriInfo;

  @Override
  public Response toResponse(UnauthorizedException exception) {
    var exceptionResponse =
        new ExceptionResponse(
            Response.Status.UNAUTHORIZED,
            LocalDateTime.now(),
            uriInfo.getAbsolutePath().getPath(),
            "Authentication is required");

    return Response.status(Response.Status.UNAUTHORIZED).entity(exceptionResponse).build();
  }
}
