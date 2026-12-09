package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class CreateTaskCommand implements ServiceCommand<CreateTaskCommand.Input, TaskResponse> {
  public record Input(String actor, UserRole actorRole, TaskCreateRequest request) {}

  @Inject TaskRepository taskRepository;

  @Override
  @Transactional
  public TaskResponse execute(Input input) {
    if (input.actorRole() == null || !input.actorRole().canCreateTasks()) {
      throw new UserForbiddenException("Your role cannot create tasks");
    }

    var request = input.request();
    var assignedTo =
        request.assignedTo() == null || request.assignedTo().isBlank()
            ? null
            : request.assignedTo();
    var task = new Task();
    task.setTitle(request.title().trim());
    task.setDescription(request.description());
    task.setStatus(TaskStatus.READY_FOR_DEVELOPMENT);

    try {
      taskRepository.persist(task, input.actor(), assignedTo);
    }
    catch (PersistenceException e) {
      log.warn("Task not created. Creator or assignee does not exist");
      throw new UserNotFoundException("Task creator or assignee not found");
    }
    log.info("Task {} created", task.getId());
    return new TaskResponse(
        task.getId(),
        task.getTitle(),
        task.getDescription(),
        task.getStatus(),
        input.actor(),
        assignedTo,
        task.getCreatedAt());
  }
}
