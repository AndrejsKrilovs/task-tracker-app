package krilovs.andrejs.app.service.user;

import java.sql.SQLException;

import jakarta.persistence.PersistenceException;

import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.mapper.exception.UserAlreadyExistsException;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegistrationCommandTest {

  @InjectMocks
  RegistrationCommand registrationCommand;

  @Mock
  UserRepository userRepository;

  @Mock
  UserMapper userMapper;

  @Mock
  PasswordService passwordService;

  User userEntity;

  UserRegistrationRequest request;

  @BeforeEach
  void setUp() {
    request = new UserRegistrationRequest("username", "password");
    userEntity = new User();
    userEntity.setUsername("username");

    Mockito.when(userMapper.toEntity(request)).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword("password")).thenReturn("hashed");
  }

  @Test
  void shouldPersistUserWithHashedPassword() {
    registrationCommand.execute(request);

    Assertions.assertEquals("hashed", userEntity.getPassword());
    Mockito.verify(userRepository).persistUser(userEntity);
  }

  @Test
  void shouldThrowUserAlreadyExistsWhenPersistFails() {
    Mockito
      .doThrow(new ConstraintViolationException("duplicate key", new SQLException("duplicate key"), "duplicate key"))
      .when(userRepository)
      .persistUser(userEntity);
    Assertions.assertThrows(UserAlreadyExistsException.class, () -> registrationCommand.execute(request));
  }

  @Test
  void shouldRethrowOtherPersistenceFailures() {
    Mockito.doThrow(new PersistenceException("connection lost")).when(userRepository).persistUser(userEntity);
    Assertions.assertThrows(PersistenceException.class, () -> registrationCommand.execute(request));
  }
}
