package krilovs.andrejs.app.repository;

import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.junit.QuarkusTest;

import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.entity.User_;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserRepositoryTest {

  @Inject
  UserRepository repository;

  @Inject
  EntityManager entityManager;

  @BeforeEach
  @AfterEach
  @Transactional
  void clean() {
    entityManager.createNativeStatement("delete from test.user_table").execute();
  }

  // роль из кэша не должна пережить смену роли и удаление пользователя
  @Test
  @Transactional
  void shouldDropCachedAccountOnUpdateAndDelete() {
    entityManager.createNativeStatement("""
      insert into test.user_table (ut_username, ut_password, ut_role, ut_created_at, ut_updated_at)
      values ('dev', 'x', 'SOFTWARE_DEVELOPER', now(), now())
      """).execute();
    Assertions.assertEquals(Optional.of(new UserAccount(UserRole.SOFTWARE_DEVELOPER)), repository.findAccount("dev"));

    // массовый update не обновляет уже загруженную сущность: сбрасываем её, чтобы проверить именно кэш
    repository.update("dev", Map.of(User_.ROLE, UserRole.QA_SPECIALIST));
    entityManager.clear();
    Assertions.assertEquals(Optional.of(new UserAccount(UserRole.QA_SPECIALIST)), repository.findAccount("dev"));

    repository.delete("dev");
    entityManager.clear();
    Assertions.assertEquals(Optional.empty(), repository.findAccount("dev"));
  }
}
