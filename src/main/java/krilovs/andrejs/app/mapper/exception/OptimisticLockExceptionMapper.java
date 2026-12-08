package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import jakarta.persistence.OptimisticLockException;

@Provider
public class OptimisticLockExceptionMapper implements ExceptionMapper<OptimisticLockException> {
  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(OptimisticLockException exception) {
    return ErrorResponses.build(Response.Status.CONFLICT, uriInfo, "Task was modified by someone else. Reload and try again");
  }
}
