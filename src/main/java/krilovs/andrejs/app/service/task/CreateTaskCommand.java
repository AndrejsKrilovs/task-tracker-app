package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.mapper.task.TaskMapper;
import krilovs.andrejs.app.repository.PersistenceErrors;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class CreateTaskCommand implements ServiceCommand<CreateTaskCommand.Input, TaskResponse> {

  public record Input(String actor, UserRole actorRole, TaskCreateRequest request) {
  }

  @Inject
  TaskRepository taskRepository;

  @Inject
  TaskMapper taskMapper;

  @Override
  @Transactional
  public TaskResponse execute(Input input) {
    if (input.actorRole() == null || !input.actorRole().canCreateTasks()) {
      throw new UserForbiddenException("Your role cannot create tasks");
    }

    var task = taskMapper.toEntity(input.request());
    var assignedTo = textOrNull(input.request().assignedTo());

    try {
      taskRepository.persist(task, input.actor(), assignedTo);
    }
    catch (PersistenceException e) {
      if (!PersistenceErrors.isConstraintViolation(e)) {
        throw e;
      }
      log.warn("Task not created. Creator or assignee does not exist");
      throw new UserNotFoundException("Task creator or assignee not found");
    }
    log.info("Task '{}' created", task.getTitle());
    return taskMapper.toDto(task, input.actor(), assignedTo);
  }

  private static String textOrNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
