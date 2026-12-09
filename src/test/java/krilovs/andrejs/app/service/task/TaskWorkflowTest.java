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
