package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.TaskListResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.task.TaskMapper;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

/** Задачи в статусе видит любая роль, для которой статус доступен (роль берётся из токена). */
@Slf4j
@RequestScoped
public class FindTasksCommand implements ServiceCommand<FindTasksCommand.Input, TaskListResponse> {
  public record Input(UserRole role, TaskStatus status, int offset, int limit) {}

  @Inject TaskRepository taskRepository;

  @Inject TaskMapper taskMapper;

  @Override
  public TaskListResponse execute(Input input) {
    if (!TaskWorkflow.statusesOf(input.role()).contains(input.status())) {
      log.warn("Role {} cannot view tasks in status {}", input.role(), input.status());
      throw new UserForbiddenException("Your role cannot view tasks in this status");
    }

    var tasks =
        taskRepository.findByStatus(input.status(), input.offset(), input.limit()).stream()
            .map(taskMapper::toDto)
            .toList();
    log.info("Selected first {} tasks in status {}", tasks.size(), input.status());
    log.info("Requested total task count for status {}", input.status());
    var result =  new TaskListResponse(tasks, taskRepository.countByStatus(input.status()));
    log.info("Total task count in status {} is {}", input.status(), result.tasksCount());
    return result;
  }
}
