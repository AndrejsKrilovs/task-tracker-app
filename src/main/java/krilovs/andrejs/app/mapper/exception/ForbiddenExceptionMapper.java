package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.ForbiddenException;

@Provider
public class ForbiddenExceptionMapper implements ExceptionMapper<ForbiddenException> {
  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(ForbiddenException exception) {
    return ErrorResponses.build(Response.Status.FORBIDDEN, uriInfo, exception.getMessage());
  }
}
