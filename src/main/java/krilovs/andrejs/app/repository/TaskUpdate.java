package krilovs.andrejs.app.repository;

import krilovs.andrejs.app.entity.TaskStatus;

import java.time.LocalDateTime;

/**
 * Fields for a single UPDATE of a task.
 *
 * @param status null = keep the stored status
 * @param assignTo blank or null = unassigned
 * @param version version the client edited (optimistic lock)
 */
public record TaskUpdate(
  Long id,
  String title,
  String description,
  TaskStatus status,
  String assignTo,
  LocalDateTime modifiedAt,
  Long version
) {
}
