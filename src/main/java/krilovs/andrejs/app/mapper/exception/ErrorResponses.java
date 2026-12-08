package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import krilovs.andrejs.app.dto.ExceptionResponse;

import java.time.LocalDateTime;

final class ErrorResponses {
  private ErrorResponses() {
  }

  static Response build(Response.Status status, UriInfo uriInfo, String message) {
    ExceptionResponse body = new ExceptionResponse(
      status,
      LocalDateTime.now(),
      uriInfo.getAbsolutePath().getPath(),
      message
    );
    return Response.status(status).entity(body).build();
  }
}
