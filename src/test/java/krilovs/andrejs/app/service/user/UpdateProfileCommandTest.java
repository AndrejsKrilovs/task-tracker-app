package krilovs.andrejs.app.service.user;

import krilovs.andrejs.app.dto.UserProfileRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.dto.UserPermissions;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.JwtService;
import krilovs.andrejs.app.service.PasswordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class UpdateProfileCommandTest {
  @InjectMocks
  UpdateProfileCommand command;

  @Mock
  UserRepository userRepository;

  @Mock
  UserMapper userMapper;

  @Mock
  PasswordService passwordService;

  @Mock
  JwtService jwtService;

  @Test
  void shouldUpdateWithoutPasswordHashingAndKeepEmailFromToken() {
    var request = new UserProfileRequest("user", "Name", "Surname", null, "");
    Mockito.when(userRepository.updateUser("user", null, null)).thenReturn(1);
    Mockito.when(jwtService.getRole()).thenReturn(UserRole.SCRUM_MASTER);
    Mockito.when(jwtService.getEmail()).thenReturn("token@test.email");
    Mockito.when(userMapper.mapRole(UserRole.SCRUM_MASTER)).thenReturn(List.of(UserPermissions.CAN_CREATE_TASK));

    UserResponse response = command.execute(request);

    Assertions.assertEquals("user", response.username());
    Assertions.assertEquals("token@test.email", response.email());
    Assertions.assertEquals(UserRole.SCRUM_MASTER, response.role());
    Assertions.assertEquals("Name", response.name());
    Assertions.assertEquals("Surname", response.surname());
    Assertions.assertEquals(List.of(UserPermissions.CAN_CREATE_TASK), response.userPermissions());
    Mockito.verify(passwordService, Mockito.never()).hashPassword(Mockito.any());
    Mockito.verify(userRepository).saveProfile("user", "Name", "Surname");
  }

  @Test
  void shouldHashPasswordAndUseNewEmailWhenProvided() {
    var request = new UserProfileRequest("john", "Name", "Surname", "secret", "new@test.email");
    Mockito.when(passwordService.hashPassword("secret")).thenReturn("hashed");
    Mockito.when(userRepository.updateUser("john", "new@test.email", "hashed")).thenReturn(1);
    Mockito.when(jwtService.getRole()).thenReturn(UserRole.PRODUCT_OWNER);

    UserResponse response = command.execute(request);

    Assertions.assertEquals("new@test.email", response.email());
    Mockito.verify(passwordService).hashPassword("secret");
    Mockito.verify(jwtService, Mockito.never()).getEmail();
  }

  @Test
  void shouldThrowWhenUserNotFound() {
    var request = new UserProfileRequest("ghost", "Name", "Surname", null, null);
    Mockito.when(userRepository.updateUser("ghost", null, null)).thenReturn(0);

    UserNotFoundException ex = Assertions.assertThrows(UserNotFoundException.class, () -> command.execute(request));
    Assertions.assertTrue(ex.getMessage().contains("ghost"));
    Mockito.verify(userRepository, Mockito.never()).saveProfile(Mockito.any(), Mockito.any(), Mockito.any());
  }
}
