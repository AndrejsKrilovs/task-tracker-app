package krilovs.andrejs.app.mapper.task;

import krilovs.andrejs.app.entity.TaskStatus;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class TaskStatusDeserializer extends ValueDeserializer<TaskStatus> {
  @Override
  public TaskStatus deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) {
    String value = jsonParser.getString();
    if (value == null || value.trim().isEmpty()) {
      return null;
    }
    try {
      return TaskStatus.valueOf(value.trim().toUpperCase());
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }
}
