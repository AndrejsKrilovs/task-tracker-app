package krilovs.andrejs.app.service.user;

import jakarta.ws.rs.ForbiddenException;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssignRoleCommandTest {
  @InjectMocks
  AssignRoleCommand command;

  @Mock
  UserRepository userRepository;

  @Mock
  UserMapper userMapper;

  @Test
  void shouldAssignRoleToAnotherUser() {
    var user = new User();
    user.setUsername("regular");
    user.setRole(UserRole.UNKNOWN);
    var dto = new UserResponse("regular", null, UserRole.QA_SPECIALIST, null, null, List.of(), null, null);
    when(userRepository.findUserByUsername("regular")).thenReturn(Optional.of(user));
    when(userMapper.toDto(user)).thenReturn(dto);

    var response = command.execute(new AssignRoleCommand.Input("owner", "regular", UserRole.QA_SPECIALIST));

    assertEquals(UserRole.QA_SPECIALIST, user.getRole());
    assertEquals(dto, response);
  }

  @Test
  void shouldRejectChangingOwnRole() {
    var input = new AssignRoleCommand.Input("owner", "owner", UserRole.QA_SPECIALIST);

    assertThrows(ForbiddenException.class, () -> command.execute(input));
    verifyNoInteractions(userRepository);
  }

  @Test
  void shouldFailWhenUserDoesNotExist() {
    when(userRepository.findUserByUsername("ghost")).thenReturn(Optional.empty());
    var input = new AssignRoleCommand.Input("owner", "ghost", UserRole.QA_SPECIALIST);

    assertThrows(UserNotFoundException.class, () -> command.execute(input));
    verify(userMapper, never()).toDto(org.mockito.ArgumentMatchers.any());
  }
}
