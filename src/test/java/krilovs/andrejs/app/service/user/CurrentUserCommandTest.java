package krilovs.andrejs.app.service.user;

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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrentUserCommandTest {
  @InjectMocks
  CurrentUserCommand command;

  @Mock
  UserRepository userRepository;

  @Mock
  UserMapper userMapper;

  @Test
  void shouldReturnCurrentUser() {
    var user = new User();
    user.setUsername("bob");
    var dto = new UserResponse("bob", null, UserRole.UNKNOWN, null, null, List.of(), null, null);
    when(userRepository.findUserByUsername("bob")).thenReturn(Optional.of(user));
    when(userMapper.toDto(user)).thenReturn(dto);

    assertEquals(dto, command.execute("bob"));
  }

  @Test
  void shouldRejectTokenOfDeletedUser() {
    when(userRepository.findUserByUsername("ghost")).thenReturn(Optional.empty());

    var ex = assertThrows(UserUnauthorizedException.class, () -> command.execute("ghost"));
    assertEquals("User 'ghost' no longer exists", ex.getMessage());
  }
}
