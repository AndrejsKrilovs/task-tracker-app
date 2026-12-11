package krilovs.andrejs.app.service.user;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Optional;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Slf4j
@ApplicationScoped
public class BootstrapOwner {
  @Inject UserRepository userRepository;

  @Inject PasswordService passwordService;

  @ConfigProperty(name = "app.bootstrap.product-owner")
  Optional<String> username;

  @ConfigProperty(name = "app.bootstrap.product-owner-password")
  Optional<String> password;

  @Transactional
  void onStart(@Observes StartupEvent event) {
    if (username.isEmpty()
        || password.isEmpty()
        || username.get().isBlank()
        || password.get().isBlank()) {
      return;
    }
    if (userRepository.findByUsername(username.get()).isPresent()) {
      return;
    }
    var owner = new User();
    owner.setUsername(username.get());
    owner.setPassword(passwordService.hashPassword(password.get()));
    owner.setRole(UserRole.PRODUCT_OWNER);
    userRepository.persistUser(owner);
    log.info("Created bootstrap product owner '{}'", owner.getUsername());
  }
}
