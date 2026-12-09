package krilovs.andrejs.app.service.user;

import java.util.Optional;
import java.util.stream.Stream;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListUsersCommandTest {
  @InjectMocks ListUsersCommand listUsersCommand;

  @Mock UserRepository userRepository;

  @Mock UserMapper userMapper;

  @Test
  void shouldReturnAllUsersForManager() {
    Mockito.when(userRepository.findAll()).thenReturn(Stream.of(new User(), new User()));

    var result =
        listUsersCommand.execute(new ListUsersCommand.Input("actor", UserRole.SCRUM_MASTER));
    Assertions.assertEquals(2, result.size());
    Mockito.verify(userRepository, Mockito.never()).findByUsername("actor");
  }

  @NullSource
  @ParameterizedTest
  @EnumSource(
      value = UserRole.class,
      names = {"SOFTWARE_DEVELOPER", "QA_SPECIALIST"})
  void shouldReturnOnlyActorForOtherRoles(UserRole role) {
    Mockito.when(userRepository.findByUsername("actor")).thenReturn(Optional.of(new User()));

    var result = listUsersCommand.execute(new ListUsersCommand.Input("actor", role));
    Assertions.assertEquals(1, result.size());
    Mockito.verify(userRepository, Mockito.never()).findAll();
  }
}
