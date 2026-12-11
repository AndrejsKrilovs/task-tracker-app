package krilovs.andrejs.app.service.task;

import java.util.List;
import java.util.stream.Stream;

import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListAssigneesCommandTest {

  @InjectMocks
  ListAssigneesCommand listAssigneesCommand;

  @Mock
  UserRepository userRepository;

  @Mock
  UserMapper userMapper;

  @Mock
  TaskWorkflow taskWorkflow;

  @Test
  void shouldReturnUsersOfRolesWorkingWithStatus() {
    var user = new User();
    var assignee = new AssigneeResponse("qa", null, null);
    Mockito.when(userRepository.findByRoles(taskWorkflow.rolesOf(TaskStatus.IN_TESTING))).thenReturn(Stream.of(user));
    Mockito.when(userMapper.toAssignee(user)).thenReturn(assignee);

    var result = listAssigneesCommand
      .execute(new ListAssigneesCommand.Input(UserRole.PRODUCT_OWNER, TaskStatus.IN_TESTING));
    Assertions.assertEquals(List.of(assignee), result);
  }

  @Test
  void shouldForbidUserWithoutRole() {
    var input = new ListAssigneesCommand.Input(null, TaskStatus.IN_TESTING);
    Assertions.assertThrows(UserForbiddenException.class, () -> listAssigneesCommand.execute(input));
  }
}
