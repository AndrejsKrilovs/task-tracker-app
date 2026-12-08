package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import krilovs.andrejs.app.service.task.TaskNotFoundException;

@Provider
public class TaskNotFoundExceptionMapper implements ExceptionMapper<TaskNotFoundException> {
  @Context
  UriInfo uriInfo;

  @Override
  public Response toResponse(TaskNotFoundException exception) {
    return ErrorResponses.build(Response.Status.NOT_FOUND, uriInfo, exception.getMessage());
  }
}
