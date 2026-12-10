package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import java.util.LinkedHashMap;
import krilovs.andrejs.app.dto.TaskUpdateRequest;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

/**
 * Права проверяются без базы: роль работает с текущим статусом, у него есть переходы, а новый
 * статус разрешён TaskWorkflow. Название меняют только роли, создающие задачи; описание и
 * исполнителя - любая роль с доступом к задаче.
 */
@Slf4j
@RequestScoped
public class UpdateTaskCommand implements ServiceCommand<UpdateTaskCommand.Input, Void> {
  public record Input(String actor, UserRole actorRole, Long id, TaskUpdateRequest request) {}

  @Inject TaskRepository taskRepository;

  @Override
  @Transactional
  public Void execute(Input input) {
    var request = input.request();
    var from = request.currentStatus();
    var next = TaskWorkflow.nextStatuses(input.actorRole(), from);
    var allowed = !next.isEmpty() && (request.status() == from || next.contains(request.status()));
    if (!allowed) {
      log.warn(
          "Role {} cannot move task {} from {} to {}",
          input.actorRole(),
          input.request.title(),
          from,
          request.status());
      throw new UserForbiddenException("Your role cannot change this task");
    }

    var changes = new LinkedHashMap<String, Object>();
    changes.put("status", request.status());
    changes.put("updatedBy", input.actor());
    changes.put("description", request.description());
    changes.put("assignedTo", textOrNull(request.assignedTo()));
    if (input.actorRole().canCreateTasks()) {
      changes.put("title", textOrNull(request.title()));
    }

    int updated;
    try {
      updated = taskRepository.update(input.id(), from, changes);
    } catch (PersistenceException e) {
      log.warn("Task {} not updated. Assignee does not exist", input.request.title());
      throw new UserNotFoundException("Task assignee not found");
    }
    if (updated == 0) {
      log.warn("Task {} not found in status {}", input.request.title(), from);
      throw new UserNotFoundException("Task not found or its status has changed");
    }
    log.info("Task {} updated", input.request.title());
    return null;
  }

  private static String textOrNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
