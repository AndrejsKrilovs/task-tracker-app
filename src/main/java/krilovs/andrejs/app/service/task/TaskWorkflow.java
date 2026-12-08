package krilovs.andrejs.app.service.task;

import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Single source of truth for task status transitions and role visibility.
 * Used both for UI hints and for server-side enforcement.
 */
public final class TaskWorkflow {
  private static final Map<TaskStatus, List<TaskStatus>> TRANSITIONS = Map.of(
    TaskStatus.READY_FOR_DEVELOPMENT, List.of(TaskStatus.IN_DEVELOPMENT),
    TaskStatus.IN_DEVELOPMENT, List.of(TaskStatus.CODE_REVIEW),
    TaskStatus.CODE_REVIEW, List.of(TaskStatus.IN_DEVELOPMENT, TaskStatus.READY_FOR_TEST),
    TaskStatus.READY_FOR_TEST, List.of(TaskStatus.IN_TESTING),
    TaskStatus.IN_TESTING, List.of(TaskStatus.REOPEN, TaskStatus.COMPLETED),
    TaskStatus.REOPEN, List.of(TaskStatus.IN_DEVELOPMENT)
  );

  private static final Map<UserRole, List<TaskStatus>> ROLE_STATUSES = Map.of(
    UserRole.PRODUCT_OWNER, Arrays.asList(TaskStatus.values()),
    UserRole.SCRUM_MASTER, Arrays.asList(TaskStatus.values()),
    UserRole.BUSINESS_ANALYST, List.of(
      TaskStatus.READY_FOR_DEVELOPMENT,
      TaskStatus.COMPLETED
    ),
    UserRole.SOFTWARE_DEVELOPER, List.of(
      TaskStatus.READY_FOR_DEVELOPMENT,
      TaskStatus.IN_DEVELOPMENT,
      TaskStatus.CODE_REVIEW,
      TaskStatus.REOPEN
    ),
    UserRole.QA_SPECIALIST, List.of(
      TaskStatus.READY_FOR_TEST,
      TaskStatus.IN_TESTING,
      TaskStatus.COMPLETED
    )
  );

  private TaskWorkflow() {
  }

  public static List<TaskStatus> transitionsFrom(TaskStatus status) {
    return TRANSITIONS.getOrDefault(status, List.of());
  }

  public static List<TaskStatus> statusesFor(UserRole role) {
    return ROLE_STATUSES.getOrDefault(role, List.of());
  }
}
