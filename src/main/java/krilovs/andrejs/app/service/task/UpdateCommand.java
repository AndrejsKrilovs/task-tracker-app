package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import krilovs.andrejs.app.dto.CreateUpdateTaskRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.repository.TaskUpdate;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

/**
 * Updates a task with a single UPDATE (no SELECT). If no row matched, one SELECT tells 404 from 409.
 */
@Slf4j
@RequestScoped
public class UpdateCommand implements ServiceCommand<CreateUpdateTaskRequest, TaskResponse> {
  @Inject
  TaskRepository taskRepository;

  @Override
  @Transactional
  public TaskResponse execute(CreateUpdateTaskRequest input) {
    if (input.version() == null) {
      throw new BadRequestException("Task version is required for update");
    }
    TaskStatus status = input.status() == TaskStatus.UNKNOWN ? null : input.status();
    LocalDateTime now = LocalDateTime.now();

    int updated = taskRepository.updateTask(new TaskUpdate(
      input.id(), input.title(), input.description(), status, input.assignTo(), now, input.version()
    ));
    if (updated == 0) {
      throw taskRepository.findTaskById(input.id()).isEmpty()
        ? new TaskNotFoundException("Task with id '%s' not found".formatted(input.id()))
        : new OptimisticLockException("Task '%s' was modified by someone else".formatted(input.id()));
    }

    log.info("Task '{}' updated successfully", input.id());
    // No SELECT: the response carries what was sent plus the values known from the UPDATE
    return new TaskResponse(
      input.id(),
      input.title(),
      isBlank(input.description()) ? null : input.description(),
      status,
      null,
      now,
      null,
      isBlank(input.assignTo()) ? null : input.assignTo(),
      input.version() + 1
    );
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
