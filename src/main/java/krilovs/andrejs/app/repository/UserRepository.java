package krilovs.andrejs.app.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.criteria.Path;

import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheKey;
import io.quarkus.cache.CacheResult;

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

  @CacheResult(cacheName = "user-accounts")
  public Optional<UserAccount> findAccount(String username) {
    return findByUsername(username).map(user -> new UserAccount(user.getRole()));
  }

  public Stream<User> findAll() {
    return entityManager.createQuery("from User order by username", User.class).getResultStream();
  }

  public Stream<User> findByRoles(Collection<UserRole> roles) {
    return entityManager.createQuery("from User where role in :roles order by username", User.class)
      .setParameter("roles", roles)
      .getResultStream();
  }

  @CacheInvalidate(cacheName = "user-accounts")
  public Integer update(@CacheKey String username, Map<String, Object> changes) {
    var cb = entityManager.getCriteriaBuilder();
    var update = cb.createCriteriaUpdate(User.class);
    var user = update.from(User.class);
    // null в changes значит «очистить поле», а не «не менять»: неизменённых полей в changes нет вовсе
    changes.forEach((field, value) -> {
      if (value == null) {
        setNull(cb, update, user.get(field));
      }
      else {
        update.set(field, value);
      }
    });
    update.set(User_.version, cb.sum(user.get(User_.version), 1L));
    update.where(cb.equal(user.get(User_.username), username));
    return entityManager.createStatement(update).execute();
  }

  private static <Y> void setNull(CriteriaBuilder cb, CriteriaUpdate<User> update, Path<Y> path) {
    update.set(path, cb.nullLiteral(path.getJavaType()));
  }

  public long countByRole(UserRole role) {
    return entityManager.createQuery("select count(u) from User u where u.role = :role", Long.class)
      .setParameter("role", role)
      .getSingleResult();
  }

  /** updatedAt пользователя - время последнего выхода; другие правки его не трогают. */
  public void touchUpdatedAt(String username) {
    entityManager.createStatement("update User set updatedAt = :now where username = :username")
      .setParameter("now", Instant.now())
      .setParameter("username", username)
      .execute();
  }

  @CacheInvalidate(cacheName = "user-accounts")
  public int delete(@CacheKey String username) {
    return entityManager.createStatement("delete from User where username = :username")
      .setParameter("username", username)
      .execute();
  }
}
