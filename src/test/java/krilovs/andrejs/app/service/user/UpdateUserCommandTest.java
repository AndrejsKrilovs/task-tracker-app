package krilovs.andrejs.app.service.user;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import krilovs.andrejs.app.dto.UserUpdateRequest;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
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
class UpdateUserCommandTest {
  @InjectMocks UpdateUserCommand updateUserCommand;

  @Mock UserRepository userRepository;

  UserUpdateRequest empty = new UserUpdateRequest(null, null, null, null);

  @ParameterizedTest
  @MethodSource("updates")
  void shouldUpdateOnlyAllowedSentFields(
      String actor, UserRole actorRole, String role, Map<String, Object> expected) {
    Mockito.when(userRepository.update("dev", expected)).thenReturn(1);

    var request = new UserUpdateRequest(role, "a@b.c", null, " ");
    updateUserCommand.execute(new UpdateUserCommand.Input(actor, actorRole, "dev", request));
  }

  @Test
  void shouldForbidNonManagerToEditAnotherUser() {
    var input = new UpdateUserCommand.Input("dev", null, "owner", empty);
    Assertions.assertThrows(UserForbiddenException.class, () -> updateUserCommand.execute(input));
  }

  @Test
  void shouldThrowNotFoundWhenNothingUpdated() {
    var input = new UpdateUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "ghost", empty);
    Assertions.assertThrows(UserNotFoundException.class, () -> updateUserCommand.execute(input));
  }

  static Map<String, Object> changes() {
    var changes = new HashMap<String, Object>();
    changes.put("email", "a@b.c");
    changes.put("surname", null);
    return changes;
  }

  static Map<String, Object> changesWithRole(UserRole role) {
    var changes = changes();
    changes.put("role", role);
    return changes;
  }

  static Stream<Arguments> updates() {
    return Stream.of(
        Arguments.of(
            "owner",
            UserRole.PRODUCT_OWNER,
            "QA_SPECIALIST",
            changesWithRole(UserRole.QA_SPECIALIST)),
        Arguments.of("owner", UserRole.PRODUCT_OWNER, " ", changesWithRole(null)),
        Arguments.of("owner", UserRole.PRODUCT_OWNER, null, changes()),
        Arguments.of("dev", UserRole.SOFTWARE_DEVELOPER, "QA_SPECIALIST", changes()));
  }
}
