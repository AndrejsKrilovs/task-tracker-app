package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.TaskStatusResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.service.JwtService;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RequestScoped
public class ShowUserAvailableTaskStatusesCommand implements ServiceCommand<Void, TaskStatusResponse> {
  @Inject
  JwtService jwtService;

  @Override
  public TaskStatusResponse execute(Void input) {
    UserRole userRole = jwtService.getGroups()
      .stream()
      .map(UserRole::valueOf)
      .findFirst()
      .orElse(UserRole.UNKNOWN);

    List<TaskStatus> taskRoles = List.copyOf(TaskWorkflow.statusesFor(userRole));
    log.info("Selected '{}' statuses", taskRoles);
    return new TaskStatusResponse(taskRoles);
  }
}
