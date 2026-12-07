package krilovs.andrejs.app.mapper.exception;

import jakarta.ws.rs.core.Response;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

/**
 * Writes {@link Response.Status} by enum name (BAD_REQUEST) instead of toString() (Bad Request).
 */
public class StatusNameSerializer extends ValueSerializer<Response.Status> {
  @Override
  public void serialize(Response.Status value, JsonGenerator generator, SerializationContext context) {
    generator.writeString(value.name());
  }
}
