package krilovs.andrejs.app.service.user;

import jakarta.persistence.PersistenceException;
import java.util.Optional;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserAlreadyExistsException;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistrationCommandTest {
  @InjectMocks RegistrationCommand registrationCommand;

  @Mock UserRepository userRepository;

  @Mock UserMapper userMapper;

  @Mock PasswordService passwordService;

  User userEntity;

  UserRegistrationRequest request;

  @BeforeEach
  void setUp() {
    registrationCommand.bootstrapProductOwner = Optional.empty();
    request = new UserRegistrationRequest("username", "password");
    userEntity = new User();
    userEntity.setUsername("username");
    userEntity.setRole(UserRole.SOFTWARE_DEVELOPER);

    Mockito.when(userMapper.toEntity(request)).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword("password")).thenReturn("hashed");
  }

  @Test
  void shouldPersistUserWithHashedPasswordAndNoRole() {
    registrationCommand.execute(request);

    Assertions.assertEquals("hashed", userEntity.getPassword());
    Assertions.assertNull(userEntity.getRole());
    Mockito.verify(userRepository).persistUser(userEntity);
  }

  @Test
  void shouldMakeConfiguredBootstrapUserProductOwner() {
    registrationCommand.bootstrapProductOwner = Optional.of("username");
    registrationCommand.execute(request);

    Assertions.assertEquals(UserRole.PRODUCT_OWNER, userEntity.getRole());
  }

  @ParameterizedTest
  @CsvSource({"' '", "someone-else"})
  void shouldNotPromoteWhenBootstrapIsBlankOrAnotherUser(String bootstrapOwner) {
    registrationCommand.bootstrapProductOwner = Optional.of(bootstrapOwner);
    registrationCommand.execute(request);

    Assertions.assertNull(userEntity.getRole());
  }

  @Test
  void shouldThrowUserAlreadyExistsWhenPersistFails() {
    Mockito.doThrow(new PersistenceException("duplicate key"))
        .when(userRepository)
        .persistUser(userEntity);
    Assertions.assertThrows(
        UserAlreadyExistsException.class, () -> registrationCommand.execute(request));
  }
}
