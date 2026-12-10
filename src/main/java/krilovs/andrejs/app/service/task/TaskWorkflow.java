package krilovs.andrejs.app.service.task;

import java.util.List;
import java.util.Map;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import lombok.experimental.UtilityClass;

@UtilityClass
public class TaskWorkflow {
  private static final Map<UserRole, List<TaskStatus>> ROLE_STATUSES =
      Map.of(
          UserRole.PRODUCT_OWNER, List.of(TaskStatus.values()),
          UserRole.SCRUM_MASTER, List.of(TaskStatus.values()),
          UserRole.BUSINESS_ANALYST,
              List.of(TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.COMPLETED),
          UserRole.SOFTWARE_DEVELOPER,
              List.of(
                  TaskStatus.READY_FOR_DEVELOPMENT,
                  TaskStatus.IN_DEVELOPMENT,
                  TaskStatus.CODE_REVIEW,
                  TaskStatus.REOPEN),
          UserRole.QA_SPECIALIST,
              List.of(TaskStatus.READY_FOR_TEST, TaskStatus.IN_TESTING, TaskStatus.COMPLETED));

  public static List<TaskStatus> statusesOf(UserRole role) {
    return role == null ? List.of() : ROLE_STATUSES.getOrDefault(role, List.of());
  }

  public static List<UserRole> rolesOf(TaskStatus status) {
    return ROLE_STATUSES.entrySet().stream()
        .filter(entry -> entry.getValue().contains(status))
        .map(Map.Entry::getKey)
        .toList();
  }
}
