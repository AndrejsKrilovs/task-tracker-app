package krilovs.andrejs.app.service.user;

import jakarta.persistence.PersistenceException;
import java.util.stream.Stream;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserInUseException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeleteUserCommandTest {
  @InjectMocks DeleteUserCommand deleteUserCommand;

  @Mock UserRepository userRepository;

  @Test
  void shouldDeleteUserForManager() {
    Mockito.when(userRepository.delete("dev")).thenReturn(1);

    deleteUserCommand.execute(new DeleteUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "dev"));
    Mockito.verify(userRepository).delete("dev");
  }

  @ParameterizedTest
  @MethodSource("forbidden")
  void shouldForbidNonManagerAndSelfDeletion(String actor, UserRole role, String username) {
    var input = new DeleteUserCommand.Input(actor, role, username);
    Assertions.assertThrows(UserForbiddenException.class, () -> deleteUserCommand.execute(input));
  }

  @Test
  void shouldThrowInUseWhenUserHasRelatedData() {
    Mockito.when(userRepository.delete("dev")).thenThrow(new PersistenceException("fk"));
    var input = new DeleteUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "dev");
    Assertions.assertThrows(UserInUseException.class, () -> deleteUserCommand.execute(input));
  }

  @Test
  void shouldThrowNotFoundWhenNothingDeleted() {
    var input = new DeleteUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "ghost");
    Assertions.assertThrows(UserNotFoundException.class, () -> deleteUserCommand.execute(input));
  }

  static Stream<Arguments> forbidden() {
    return Stream.of(
        // не менеджеры: без роли и обычные роли
        Arguments.of("dev", null, "owner"),
        Arguments.of("dev", UserRole.SOFTWARE_DEVELOPER, "owner"),
        Arguments.of("dev", UserRole.QA_SPECIALIST, "owner"),
        // менеджер не может удалить себя
        Arguments.of("owner", UserRole.PRODUCT_OWNER, "owner"));
  }
}
