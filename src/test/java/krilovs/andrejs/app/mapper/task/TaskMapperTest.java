package krilovs.andrejs.app.mapper.task;

import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.entity.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

/** Только ручные default-методы: остальное генерирует MapStruct. */
class TaskMapperTest {
  TaskMapper mapper = Mockito.mock(TaskMapper.class, Mockito.CALLS_REAL_METHODS);

  @ParameterizedTest
  @CsvSource(
      nullValues = "null",
      value = {
        "John,Doe,John Doe",
        "John,null,John",
        "null,Doe,Doe",
        "' ',' ',username",
        "null,null,username"
      })
  void shouldUseFullNameOrUsernameAsDisplayName(String name, String surname, String expected) {
    var user = new User();
    user.setUsername("username");
    user.setName(name);
    user.setSurname(surname);

    Assertions.assertEquals(expected, mapper.displayName(user));
  }

  @Test
  void shouldReturnNullDisplayNameForMissingUser() {
    Assertions.assertNull(mapper.displayName(null));
  }

  @ParameterizedTest
  @CsvSource(
      nullValues = "null",
      value = {"dev", "null"})
  void shouldBuildAssigneeOnlyFromUsername(String username) {
    var expected = username == null ? null : new AssigneeResponse(username, null, null);

    Assertions.assertEquals(expected, mapper.assigneeOf(username));
  }
}
