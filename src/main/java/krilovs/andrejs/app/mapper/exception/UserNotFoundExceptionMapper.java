package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import krilovs.andrejs.app.service.user.UserNotFoundException;

@Provider
public class UserNotFoundExceptionMapper implements ExceptionMapper<UserNotFoundException> {
  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(UserNotFoundException exception) {
    return ErrorResponses.build(Response.Status.NOT_FOUND, uriInfo, exception.getMessage());
  }
}
