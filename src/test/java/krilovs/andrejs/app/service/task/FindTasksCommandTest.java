package krilovs.andrejs.app.service.task;

import java.util.List;

import krilovs.andrejs.app.dto.TaskPageRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.task.TaskMapper;
import krilovs.andrejs.app.repository.TaskRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FindTasksCommandTest {

  @InjectMocks
  FindTasksCommand findTasksCommand;

  @Mock
  TaskRepository taskRepository;

  @Mock
  TaskMapper taskMapper;

  @Spy
  TaskWorkflow taskWorkflow;

  @Test
  void shouldReturnPageWithTotalCount() {
    var task = new Task();
    task.setStatus(TaskStatus.IN_TESTING);
    var nextStatuses = List.of(TaskStatus.REOPEN, TaskStatus.COMPLETED);
    var response = new TaskResponse(
      1L, "title", null, TaskStatus.IN_TESTING, "owner", null, null, null, 0L, nextStatuses
    );
    Mockito.when(taskRepository.findByStatus(TaskStatus.IN_TESTING, 5, 5)).thenReturn(List.of(task));
    Mockito.when(taskRepository.countByStatus(TaskStatus.IN_TESTING)).thenReturn(7L);
    Mockito.when(taskMapper.toDto(task, nextStatuses)).thenReturn(response);

    var page = new TaskPageRequest(TaskStatus.IN_TESTING, 5, 5);
    var result = findTasksCommand.execute(new FindTasksCommand.Input(UserRole.QA_SPECIALIST, page));

    Assertions.assertEquals(List.of(response), result.tasks());
    Assertions.assertEquals(7L, result.tasksCount());
  }

  @NullSource
  @ParameterizedTest
  @EnumSource(
    value = UserRole.class,
    names = {"BUSINESS_ANALYST", "QA_SPECIALIST"}
  )
  void shouldForbidStatusNotAvailableForRole(UserRole role) {
    var input = new FindTasksCommand.Input(role, new TaskPageRequest(TaskStatus.IN_DEVELOPMENT, 0, 5));
    Assertions.assertThrows(UserForbiddenException.class, () -> findTasksCommand.execute(input));
  }
}
