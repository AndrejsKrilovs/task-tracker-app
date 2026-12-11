package krilovs.andrejs.app.service.user;

import java.util.Optional;

import io.quarkus.runtime.StartupEvent;

import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BootstrapOwnerTest {

  @InjectMocks
  BootstrapOwner bootstrapOwner;

  @Mock
  UserRepository userRepository;

  @Mock
  PasswordService passwordService;

  StartupEvent event = new StartupEvent();

  @Test
  void shouldCreateProductOwner() {
    bootstrapOwner.username = Optional.of("owner");
    bootstrapOwner.password = Optional.of("secret");
    Mockito.when(userRepository.findByUsername("owner")).thenReturn(Optional.empty());
    Mockito.when(passwordService.hashPassword("secret")).thenReturn("hashed");

    bootstrapOwner.onStart(event);

    var captor = ArgumentCaptor.forClass(User.class);
    Mockito.verify(userRepository).persistUser(captor.capture());
    Assertions.assertEquals("owner", captor.getValue().getUsername());
    Assertions.assertEquals("hashed", captor.getValue().getPassword());
    Assertions.assertEquals(UserRole.PRODUCT_OWNER, captor.getValue().getRole());
  }

  @Test
  void shouldSkipWhenOwnerExists() {
    bootstrapOwner.username = Optional.of("owner");
    bootstrapOwner.password = Optional.of("secret");
    Mockito.when(userRepository.findByUsername("owner")).thenReturn(Optional.of(new User()));

    bootstrapOwner.onStart(event);
    Mockito.verify(userRepository, Mockito.never()).persistUser(Mockito.any());
  }

  @ParameterizedTest
  @CsvSource(
    value = {"owner,", "owner,' '", ",secret", "' ',secret"},
    nullValues = ""
  )
  void shouldSkipWhenNotConfigured(String name, String pass) {
    bootstrapOwner.username = Optional.ofNullable(name);
    bootstrapOwner.password = Optional.ofNullable(pass);
    bootstrapOwner.onStart(event);
    Mockito.verifyNoInteractions(userRepository);
  }
}
