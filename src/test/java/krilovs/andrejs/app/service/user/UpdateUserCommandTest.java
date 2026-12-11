package krilovs.andrejs.app.service.user;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import krilovs.andrejs.app.dto.UserUpdateRequest;
import krilovs.andrejs.app.entity.User;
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

  @InjectMocks
  UpdateUserCommand updateUserCommand;

  @Mock
  UserRepository userRepository;

  UserUpdateRequest empty = new UserUpdateRequest(null, null, null, null);

  @ParameterizedTest
  @MethodSource("updates")
  void shouldUpdateOnlyAllowedSentFields(Update update) {
    // роль целевого пользователя читается, только когда менеджер прислал роль
    Mockito.lenient()
      .when(userRepository.findByUsername("dev"))
      .thenReturn(Optional.of(user(UserRole.SOFTWARE_DEVELOPER)));
    Mockito.when(userRepository.update("dev", update.expected())).thenReturn(1);

    var request = new UserUpdateRequest(update.role(), "a@b.c", null, " ");
    updateUserCommand.execute(new UpdateUserCommand.Input(update.actor(), update.actorRole(), "dev", request));
  }

  @Test
  void shouldForbidNonManagerToEditAnotherUser() {
    var input = new UpdateUserCommand.Input("dev", null, "owner", empty);
    Assertions.assertThrows(UserForbiddenException.class, () -> updateUserCommand.execute(input));
  }

  @ParameterizedTest
  @MethodSource("ownerRoleChanges")
  void shouldAllowOnlyProductOwnerToGrantOrRevokeProductOwner(UserRole actorRole, UserRole oldRole, String newRole) {
    Mockito.when(userRepository.findByUsername("dev")).thenReturn(Optional.of(user(oldRole)));
    var request = new UserUpdateRequest(newRole, null, null, null);
    var input = new UpdateUserCommand.Input("analyst", actorRole, "dev", request);

    Assertions.assertThrows(UserForbiddenException.class, () -> updateUserCommand.execute(input));
    Mockito.verify(userRepository, Mockito.never()).update(Mockito.any(), Mockito.any());
  }

  @Test
  void shouldKeepTheLastProductOwner() {
    Mockito.when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user(UserRole.PRODUCT_OWNER)));
    Mockito.when(userRepository.countByRole(UserRole.PRODUCT_OWNER)).thenReturn(1L);
    var request = new UserUpdateRequest("", null, null, null);
    var input = new UpdateUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "owner", request);

    Assertions.assertThrows(UserForbiddenException.class, () -> updateUserCommand.execute(input));
    Mockito.verify(userRepository, Mockito.never()).update(Mockito.any(), Mockito.any());
  }

  @Test
  void shouldLetProductOwnerRevokeRoleWhenAnotherOwnerRemains() {
    Mockito.when(userRepository.findByUsername("second")).thenReturn(Optional.of(user(UserRole.PRODUCT_OWNER)));
    Mockito.when(userRepository.countByRole(UserRole.PRODUCT_OWNER)).thenReturn(2L);
    Mockito.when(userRepository.update(Mockito.eq("second"), Mockito.any())).thenReturn(1);
    var request = new UserUpdateRequest("QA_SPECIALIST", null, null, null);

    updateUserCommand.execute(new UpdateUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "second", request));
    Mockito.verify(userRepository).update("second", Map.of("role", UserRole.QA_SPECIALIST));
  }

  @Test
  void shouldThrowNotFoundWhenNothingUpdated() {
    var input = new UpdateUserCommand.Input("owner", UserRole.PRODUCT_OWNER, "ghost", empty);
    Assertions.assertThrows(UserNotFoundException.class, () -> updateUserCommand.execute(input));
  }

  static Stream<Arguments> ownerRoleChanges() {
    return Stream.of(
      // выдать роль владельца
      Arguments.of(UserRole.BUSINESS_ANALYST, UserRole.SOFTWARE_DEVELOPER, "PRODUCT_OWNER"),
      Arguments.of(UserRole.SCRUM_MASTER, null, "PRODUCT_OWNER"),
      // снять или заменить роль владельца
      Arguments.of(UserRole.BUSINESS_ANALYST, UserRole.PRODUCT_OWNER, ""),
      Arguments.of(UserRole.SCRUM_MASTER, UserRole.PRODUCT_OWNER, "QA_SPECIALIST")
    );
  }

  static User user(UserRole role) {
    var user = new User();
    user.setRole(role);
    return user;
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

  static Stream<Update> updates() {
    return Stream.of(
      new Update("owner", UserRole.PRODUCT_OWNER, "QA_SPECIALIST", changesWithRole(UserRole.QA_SPECIALIST)),
      new Update("owner", UserRole.PRODUCT_OWNER, " ", changesWithRole(null)),
      new Update("owner", UserRole.PRODUCT_OWNER, null, changes()),
      new Update("dev", UserRole.SOFTWARE_DEVELOPER, "QA_SPECIALIST", changes())
    );
  }

  record Update(
    String actor,
    UserRole actorRole,
    String role,
    Map<String, Object> expected) {
  }
}
