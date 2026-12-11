package krilovs.andrejs.app.service.task;

import java.sql.SQLException;

import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.mapper.task.TaskMapper;
import krilovs.andrejs.app.repository.TaskRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateTaskCommandTest {

  @InjectMocks
  CreateTaskCommand createTaskCommand;

  @Mock
  TaskRepository taskRepository;

  @Mock
  TaskMapper taskMapper;

  TaskCreateRequest request = new TaskCreateRequest("title", "details", "dev");

  Task task = new Task();

  @BeforeEach
  void setUp() {
    Mockito.lenient().when(taskMapper.toEntity(request)).thenReturn(task);
  }

  @ParameterizedTest
  @CsvSource(
    value = {"dev,dev", "' dev ',dev", "' ',", ","},
    nullValues = ""
  )
  void shouldPersistTaskWithCreatorAndNormalizedAssignee(String assignedTo, String expected) {
    var normalized = new TaskCreateRequest("title", "details", assignedTo);
    Mockito.when(taskMapper.toEntity(normalized)).thenReturn(task);

    createTaskCommand.execute(new CreateTaskCommand.Input("owner", UserRole.PRODUCT_OWNER, normalized));

    Mockito.verify(taskRepository).persist(task, "owner", expected);
  }

  @NullSource
  @ParameterizedTest
  @EnumSource(
    value = UserRole.class,
    names = {"SOFTWARE_DEVELOPER", "QA_SPECIALIST"}
  )
  void shouldForbidRolesWithoutCreateAccess(UserRole role) {
    var input = new CreateTaskCommand.Input("dev", role, request);
    Assertions.assertThrows(UserForbiddenException.class, () -> createTaskCommand.execute(input));
  }

  @Test
  void shouldThrowNotFoundWhenCreatorOrAssigneeDoesNotExist() {
    Mockito.doThrow(new ConstraintViolationException("fk", new SQLException("fk"), "fk"))
      .when(taskRepository)
      .persist(Mockito.any(), Mockito.any(), Mockito.any());
    var input = new CreateTaskCommand.Input("owner", UserRole.PRODUCT_OWNER, request);
    Assertions.assertThrows(UserNotFoundException.class, () -> createTaskCommand.execute(input));
  }
}
