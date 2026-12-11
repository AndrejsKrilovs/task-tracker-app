package krilovs.andrejs.app.service.task;

import java.util.LinkedHashMap;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

import krilovs.andrejs.app.dto.TaskUpdateRequest;
import krilovs.andrejs.app.entity.Task_;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.TaskConflictException;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.repository.TaskVersion;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

/**
 * Права проверяются без базы: роль работает с текущим статусом, у него есть переходы, а новый статус разрешён TaskWorkflow. Название меняют только
 * роли, создающие задачи; описание и исполнителя - любая роль с доступом к задаче.
 */
@Slf4j
@RequestScoped
public class UpdateTaskCommand implements ServiceCommand<UpdateTaskCommand.Input, Void> {

  public record Input(String actor, UserRole actorRole, Long id, TaskUpdateRequest request) {
  }

  @Inject
  TaskRepository taskRepository;

  @Inject
  TaskWorkflow taskWorkflow;

  @Override
  @Transactional
  public Void execute(Input input) {
    var request = input.request();
    var from = request.currentStatus();
    var next = taskWorkflow.nextStatuses(input.actorRole(), from);
    var allowed = !next.isEmpty() && (request.status() == from || next.contains(request.status()));
    if (!allowed) {
      log.warn("Role {} cannot move task {} from {} to {}", input.actorRole(), input.request.title(), from, request.status());
      throw new UserForbiddenException("Your role cannot change this task");
    }

    var changes = new LinkedHashMap<String, Object>();
    changes.put(Task_.STATUS, request.status());
    changes.put(Task_.UPDATED_BY, input.actor());
    changes.put(Task_.DESCRIPTION, request.description());
    changes.put(Task_.ASSIGNED_TO, textOrNull(request.assignedTo()));
    if (input.actorRole().canCreateTasks()) {
      changes.put(Task_.TITLE, textOrNull(request.title()));
    }

    int updated;
    try {
      updated = taskRepository.update(new TaskVersion(input.id(), from, request.version()), changes);
    }
    catch (PersistenceException e) {
      log.warn("Task {} not updated. Assignee does not exist", input.request.title());
      throw new UserNotFoundException("Task assignee not found");
    }
    if (updated == 0) {
      // обновить не удалось: задачи нет вовсе или её уже изменили (статус или версия)
      if (taskRepository.exists(input.id())) {
        log.warn("Task {} was changed since the client read it", input.id());
        throw new TaskConflictException("Task was changed by someone else, reload it");
      }
      log.warn("Task {} not found", input.id());
      throw new UserNotFoundException("Task not found");
    }
    log.info("Task {} updated", input.request.title());
    return null;
  }

  private static String textOrNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
