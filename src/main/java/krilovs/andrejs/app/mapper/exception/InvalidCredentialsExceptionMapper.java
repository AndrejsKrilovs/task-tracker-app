package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import krilovs.andrejs.app.service.user.InvalidCredentialsException;

@Provider
public class InvalidCredentialsExceptionMapper implements ExceptionMapper<InvalidCredentialsException> {
  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(InvalidCredentialsException exception) {
    return ErrorResponses.build(Response.Status.UNAUTHORIZED, uriInfo, exception.getMessage());
  }
}
