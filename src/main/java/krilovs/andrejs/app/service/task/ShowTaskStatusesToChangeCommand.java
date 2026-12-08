package krilovs.andrejs.app.service.task;

import jakarta.enterprise.context.RequestScoped;
import krilovs.andrejs.app.dto.TaskStatusResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RequestScoped
public class ShowTaskStatusesToChangeCommand implements ServiceCommand<TaskStatus, TaskStatusResponse> {
  @Override
  public TaskStatusResponse execute(TaskStatus input) {
    List<TaskStatus> taskRoles = TaskWorkflow.transitionsFrom(input);
    log.info("Selected '{}' statuses", taskRoles);
    return new TaskStatusResponse(taskRoles);
  }
}
