package krilovs.andrejs.app.service.task;

import jakarta.persistence.PersistenceException;
import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.TaskRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateTaskCommandTest {
  @InjectMocks CreateTaskCommand createTaskCommand;

  @Mock TaskRepository taskRepository;

  TaskCreateRequest request = new TaskCreateRequest(" title ", "details", " ");

  @Test
  void shouldCreateTaskReadyForDevelopmentWithoutBlankAssignee() {
    var input = new CreateTaskCommand.Input("owner", UserRole.PRODUCT_OWNER, request);

    var response = createTaskCommand.execute(input);

    var captor = ArgumentCaptor.forClass(Task.class);
    Mockito.verify(taskRepository).persist(captor.capture(), Mockito.eq("owner"), Mockito.isNull());
    Assertions.assertEquals("title", captor.getValue().getTitle());
    Assertions.assertEquals(TaskStatus.READY_FOR_DEVELOPMENT, response.status());
    Assertions.assertNull(response.assignedTo());
  }

  @NullSource
  @ParameterizedTest
  @EnumSource(
      value = UserRole.class,
      names = {"SOFTWARE_DEVELOPER", "QA_SPECIALIST"})
  void shouldForbidRolesWithoutCreateAccess(UserRole role) {
    var input = new CreateTaskCommand.Input("dev", role, request);
    Assertions.assertThrows(UserForbiddenException.class, () -> createTaskCommand.execute(input));
  }

  @Test
  void shouldThrowNotFoundWhenAssigneeDoesNotExist() {
    Mockito.doThrow(new PersistenceException("fk"))
        .when(taskRepository)
        .persist(Mockito.any(), Mockito.any(), Mockito.any());
    var input = new CreateTaskCommand.Input("owner", UserRole.PRODUCT_OWNER, request);
    Assertions.assertThrows(UserNotFoundException.class, () -> createTaskCommand.execute(input));
  }
}
