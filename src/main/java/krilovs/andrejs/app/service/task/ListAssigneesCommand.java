package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.List;
import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class ListAssigneesCommand
    implements ServiceCommand<ListAssigneesCommand.Input, List<AssigneeResponse>> {
  public record Input(UserRole actorRole, TaskStatus status) {}

  @Inject UserRepository userRepository;

  @Inject UserMapper userMapper;

  @Override
  public List<AssigneeResponse> execute(Input input) {
    if (input.actorRole() == null || !input.actorRole().canCreateTasks()) {
      log.warn("Your role cannot assign tasks");
      throw new UserForbiddenException("Your role cannot assign tasks");
    }
    var result =
        userRepository
            .findByRoles(TaskWorkflow.rolesOf(input.status()))
            .map(userMapper::toAssignee)
            .toList();
    log.info("Selected {} users", result.size());
    return result;
  }
}
