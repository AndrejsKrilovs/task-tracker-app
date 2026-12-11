package krilovs.andrejs.app.mapper.exception;

import io.quarkus.security.AuthenticationFailedException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.LocalDateTime;
import krilovs.andrejs.app.dto.ExceptionResponse;

/** Токен есть, но недействителен: неверная подпись, истёк срок, чужой издатель. */
@Provider
public class AuthenticationFailedExceptionMapper
    implements ExceptionMapper<AuthenticationFailedException> {
  @Context UriInfo uriInfo;

  @Override
  public Response toResponse(AuthenticationFailedException exception) {
    var exceptionResponse =
        new ExceptionResponse(
            Response.Status.UNAUTHORIZED,
            LocalDateTime.now(),
            uriInfo.getAbsolutePath().getPath(),
            "Invalid or expired token");

    return Response.status(Response.Status.UNAUTHORIZED).entity(exceptionResponse).build();
  }
}
