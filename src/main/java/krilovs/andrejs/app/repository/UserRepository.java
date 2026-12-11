package krilovs.andrejs.app.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.entity.User_;

@RequestScoped
public class UserRepository {
  @Inject
  EntityManager entityManager;

  public void persistUser(User userEntity) {
    entityManager.persist(userEntity);
    entityManager.flush();
  }

  public Optional<User> findByUsername(String username) {
    return Optional.ofNullable(entityManager.find(User.class, username));
  }

  public Stream<User> findAll() {
    return entityManager.createQuery("from User order by username", User.class).getResultStream();
  }

  public Stream<User> findByRoles(Collection<UserRole> roles) {
    return entityManager.createQuery("from User where role in :roles order by username", User.class)
      .setParameter("roles", roles)
      .getResultStream();
  }

  public Integer update(String username, Map<String, Object> changes) {
    var cb = entityManager.getCriteriaBuilder();
    var update = cb.createCriteriaUpdate(User.class);
    var user = update.from(User.class);
    changes.keySet()
      .stream()
      .filter(field -> changes.get(field) != null)
      .forEach(field -> update.set(field, changes.get(field)));
    update.set(User_.version, cb.sum(user.get(User_.version), 1L));
    update.where(cb.equal(user.get(User_.username), username));
    return entityManager.createStatement(update).execute();
  }

  /** updatedAt пользователя - время последнего выхода; другие правки его не трогают. */
  public void touchUpdatedAt(String username) {
    entityManager.createStatement("update User set updatedAt = :now where username = :username")
      .setParameter("now", Instant.now())
      .setParameter("username", username)
      .execute();
  }

  public int delete(String username) {
    return entityManager.createStatement("delete from User where username = :username")
      .setParameter("username", username)
      .execute();
  }
}
