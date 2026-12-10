package krilovs.andrejs.app.service.task;

import java.util.List;
import java.util.stream.Stream;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class TaskWorkflowTest {
  @ParameterizedTest
  @MethodSource("roles")
  void shouldFindRolesWorkingWithStatus(TaskStatus status, List<UserRole> expected) {
    var actual = TaskWorkflow.rolesOf(status);
    Assertions.assertTrue(actual.containsAll(expected) && expected.containsAll(actual));
  }

  @ParameterizedTest
  @MethodSource("transitions")
  void shouldFindNextStatusesOfRole(UserRole role, TaskStatus from, List<TaskStatus> expected) {
    Assertions.assertEquals(expected, TaskWorkflow.nextStatuses(role, from));
  }

  static Stream<Arguments> transitions() {
    return Stream.of(
        Arguments.of(
            UserRole.SOFTWARE_DEVELOPER,
            TaskStatus.CODE_REVIEW,
            List.of(TaskStatus.IN_DEVELOPMENT, TaskStatus.READY_FOR_TEST)),
        Arguments.of(
            UserRole.QA_SPECIALIST,
            TaskStatus.IN_TESTING,
            List.of(TaskStatus.REOPEN, TaskStatus.COMPLETED)),
        Arguments.of(UserRole.QA_SPECIALIST, TaskStatus.CODE_REVIEW, List.of()),
        Arguments.of(UserRole.PRODUCT_OWNER, TaskStatus.COMPLETED, List.of()),
        Arguments.of(null, TaskStatus.IN_TESTING, List.of()));
  }

  static Stream<Arguments> roles() {
    return Stream.of(
        Arguments.of(
            TaskStatus.READY_FOR_DEVELOPMENT,
            List.of(
                UserRole.PRODUCT_OWNER,
                UserRole.SCRUM_MASTER,
                UserRole.BUSINESS_ANALYST,
                UserRole.SOFTWARE_DEVELOPER)),
        Arguments.of(
            TaskStatus.IN_TESTING,
            List.of(UserRole.PRODUCT_OWNER, UserRole.SCRUM_MASTER, UserRole.QA_SPECIALIST)));
  }
}
