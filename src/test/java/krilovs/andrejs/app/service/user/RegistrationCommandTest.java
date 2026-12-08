package krilovs.andrejs.app.service.user;

import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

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
  Validator validator;

  @BeforeEach
  void setUp() {
    try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
      validator = validatorFactory.getValidator();
    }

    registrationCommand.bootstrapProductOwner = Optional.empty();

    userEntity = new User();
    userEntity.setUsername("username");
    userEntity.setEmail("some@test.email");
    userEntity.setRole(UserRole.SOFTWARE_DEVELOPER);
  }

  @ParameterizedTest(name = "username={0}, password={1}, email={2}, role={3}")
  @CsvSource(value = {
    "username,password,'',''",
    "username,password,some@test.email,''",
    "username,password,some@test.email,SOFTWARE_DEVELOPER"
  })
  void shouldRegisterNewUserSuccessfully(String username, String password, String email, String roleString) {
    UserRegistrationRequest request = new UserRegistrationRequest(username, password, email);

    Mockito.when(userMapper.toEntity(Mockito.any(UserRegistrationRequest.class))).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword(Mockito.any())).thenReturn("hashedPassword");
    Mockito.when(userMapper.toDto(Mockito.any())).thenAnswer(invocation -> {
      User user = invocation.getArgument(0);
      return new UserResponse(
        user.getUsername(),
        user.getEmail(),
        user.getRole(),
        user.getCreatedAt(),
        user.getLastVisitAt(),
        List.of(),
        null,
        null
      );
    });

    UserResponse response = registrationCommand.execute(request);

    Assertions.assertEquals("username", response.username());
    Assertions.assertEquals("some@test.email", response.email());
    Assertions.assertEquals(UserRole.UNKNOWN, response.role());
    Assertions.assertNotNull(response.createdAt());
    Assertions.assertTrue(response.userPermissions().isEmpty());

    Mockito.verify(userRepository).persistUser(userEntity);
    Assertions.assertEquals("hashedPassword", userEntity.getPassword());
  }

  @Test
  void shouldMakeConfiguredBootstrapUserProductOwner() {
    registrationCommand.bootstrapProductOwner = Optional.of("username");
    UserRegistrationRequest request = new UserRegistrationRequest("username", "password", null);
    Mockito.when(userMapper.toEntity(Mockito.any(UserRegistrationRequest.class))).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword(Mockito.any())).thenReturn("hashed");

    registrationCommand.execute(request);

    Assertions.assertEquals(UserRole.PRODUCT_OWNER, userEntity.getRole());
  }

  @Test
  void shouldIgnoreBlankBootstrapProductOwner() {
    registrationCommand.bootstrapProductOwner = Optional.of(" ");
    UserRegistrationRequest request = new UserRegistrationRequest("username", "password", null);
    Mockito.when(userMapper.toEntity(Mockito.any(UserRegistrationRequest.class))).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword(Mockito.any())).thenReturn("hashed");

    registrationCommand.execute(request);

    Assertions.assertEquals(UserRole.UNKNOWN, userEntity.getRole());
  }

  @Test
  void shouldNotPromoteOtherUsersToProductOwner() {
    registrationCommand.bootstrapProductOwner = Optional.of("someone-else");
    UserRegistrationRequest request = new UserRegistrationRequest("username", "password", null);
    Mockito.when(userMapper.toEntity(Mockito.any(UserRegistrationRequest.class))).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword(Mockito.any())).thenReturn("hashed");

    registrationCommand.execute(request);

    Assertions.assertEquals(UserRole.UNKNOWN, userEntity.getRole());
  }

  @Test
  void shouldThrowUserAlreadyExistsOnConstraintViolation() {
    UserRegistrationRequest request = new UserRegistrationRequest("username", "password", null);
    Mockito.when(userMapper.toEntity(request)).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword("password")).thenReturn("hashed");
    Mockito.doThrow(new PersistenceException(new ConstraintViolationException("duplicate key", null, "pk_user")))
      .when(userRepository).persistUser(userEntity);

    UserException ex = Assertions.assertThrows(UserException.class, () -> registrationCommand.execute(request));
    Assertions.assertTrue(ex.getMessage().contains("already exists"));
  }

  @Test
  void shouldRethrowOtherPersistenceErrors() {
    UserRegistrationRequest request = new UserRegistrationRequest("username", "password", null);
    Mockito.when(userMapper.toEntity(request)).thenReturn(userEntity);
    Mockito.when(passwordService.hashPassword("password")).thenReturn("hashed");
    Mockito.doThrow(new PersistenceException("connection lost")).when(userRepository).persistUser(userEntity);

    Assertions.assertThrows(PersistenceException.class, () -> registrationCommand.execute(request));
  }

  @ParameterizedTest
  @MethodSource("validRequests")
  void shouldPassValidationsWithValidValues(UserRegistrationRequest request) {
    Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);
    Assertions.assertTrue(violations.isEmpty());
  }

  @ParameterizedTest
  @MethodSource("invalidRequests")
  void shouldFailValidationsWithIncorrectValues(UserRegistrationRequest request) {
    Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);
    Assertions.assertFalse(violations.isEmpty());
  }

  static Stream<Arguments> validRequests() {
    UserRegistrationRequest validRequest1 = new UserRegistrationRequest(
      "username", "pass", null);
    UserRegistrationRequest validRequest2 = new UserRegistrationRequest(
      "username", "pass", "email@test.com");

    return Stream.of(Arguments.of(validRequest1), Arguments.of(validRequest2));
  }

  static Stream<Arguments> invalidRequests() {
    UserRegistrationRequest incorrectRequest1 = new UserRegistrationRequest(
      null, null, null
    );
    UserRegistrationRequest incorrectRequest2 = new UserRegistrationRequest(
      "username", null, null
    );
    UserRegistrationRequest incorrectRequest3 = new UserRegistrationRequest(
      null, "pass", null
    );
    UserRegistrationRequest incorrectRequest4 = new UserRegistrationRequest(
      "username", "pass", "fake_email"
    );

    return Stream.of(
      Arguments.of(incorrectRequest1),
      Arguments.of(incorrectRequest2),
      Arguments.of(incorrectRequest3),
      Arguments.of(incorrectRequest4)
    );
  }
}
