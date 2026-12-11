package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import krilovs.andrejs.app.dto.TaskListResponse;
import krilovs.andrejs.app.dto.TaskPageRequest;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.task.TaskMapper;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class FindTasksCommand implements ServiceCommand<FindTasksCommand.Input, TaskListResponse> {

  public record Input(UserRole role, TaskPageRequest page) {
  }

  @Inject
  TaskRepository taskRepository;

  @Inject
  TaskMapper taskMapper;

  @Inject
  TaskWorkflow taskWorkflow;

  @Override
  public TaskListResponse execute(Input input) {
    if (!taskWorkflow.statusesOf(input.role()).contains(input.page().status())) {
      log.warn("Role {} cannot view tasks in status {}", input.role(), input.page().status());
      throw new UserForbiddenException("Your role cannot view tasks in this status");
    }

    var tasks = taskRepository
      .findByStatus(input.page().status(), input.page().offset(), input.page().limit())
      .stream()
      .map(task -> taskMapper.toDto(task, taskWorkflow.nextStatuses(input.role(), task.getStatus())))
      .toList();

    log.info("Selected first {} tasks in status {}", tasks.size(), input.page().status());
    log.info("Requested total task count for status {}", input.page().status());
    var result = new TaskListResponse(tasks, taskRepository.countByStatus(input.page().status()));
    log.info("Total task count in status {} is {}", input.page().status(), result.tasksCount());
    return result;
  }
}
