package krilovs.andrejs.app.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Statement;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaQuery;
import krilovs.andrejs.app.dto.UserProfileRequest;
import krilovs.andrejs.app.entity.Profile;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Plain unit test: the JPA API is mocked, criteria builder calls are answered by deep stubs.
 */
class UserRepositoryTest {
  EntityManager entityManager;
  UserRepository repository;

  @BeforeEach
  void setUp() {
    entityManager = mock(EntityManager.class, RETURNS_DEEP_STUBS);
    repository = new UserRepository();
    repository.entityManager = entityManager;
  }

  @Test
  void shouldFindUserByUsername() {
    var user = new User();
    TypedQuery<User> query = typedQuery();
    when(query.getResultStream()).thenReturn(Stream.of(user));
    doReturn(query).when(entityManager).createQuery(any(CriteriaQuery.class));

    assertSame(user, repository.findUserByUsername("bob").orElseThrow());
    verify(query).setParameter("username", "bob");
  }

  @Test
  void shouldReturnEmptyWhenUserIsNotFound() {
    TypedQuery<User> query = typedQuery();
    when(query.getResultStream()).thenReturn(Stream.empty());
    doReturn(query).when(entityManager).createQuery(any(CriteriaQuery.class));

    assertTrue(repository.findUserByUsername("nobody").isEmpty());
  }

  @Test
  void shouldPersistAndFlushUser() {
    var user = new User();
    user.setUsername("bob");

    repository.persistUser(user);

    verify(entityManager).persist(user);
    verify(entityManager).flush();
  }

  @Test
  void shouldUpdateLastVisitWithSingleUpdateStatement() {
    var statement = mock(Statement.class, RETURNS_SELF);
    when(statement.execute()).thenReturn(1);
    when(entityManager.createStatement(any(String.class))).thenReturn(statement);

    assertEquals(Integer.valueOf(1), repository.updateUserLastVisitForUser("bob"));

    verify(statement).setParameter("username", "bob");
    verify(statement).execute();
    verify(entityManager, never()).find(any(), any());
  }

  @Test
  void shouldReportZeroWhenNoUserWasUpdated() {
    var statement = mock(Statement.class, RETURNS_SELF);
    when(statement.execute()).thenReturn(0);
    when(entityManager.createStatement(any(String.class))).thenReturn(statement);

    assertEquals(Integer.valueOf(0), repository.updateUserLastVisitForUser("ghost"));
  }

  @Test
  void shouldUpdateUserWithSingleStatement() {
    var statement = mock(Statement.class, RETURNS_SELF);
    when(statement.execute()).thenReturn(1);
    when(entityManager.createStatement(any(String.class))).thenReturn(statement);

    assertEquals(1, repository.updateUser("bob", "new@test.email", "hash"));

    verify(statement).setParameter("email", "new@test.email");
    verify(statement).setParameter("password", "hash");
    verify(statement).setParameter("username", "bob");
    verify(entityManager, never()).find(any(), any());
  }

  @Test
  void shouldUpdateExistingProfileWithoutInsert() {
    var statement = mock(Statement.class, RETURNS_SELF);
    when(statement.execute()).thenReturn(1);
    when(entityManager.createStatement(any(String.class))).thenReturn(statement);

    repository.saveProfile("bob", "Name", "Surname");

    verify(statement).setParameter("name", "Name");
    verify(entityManager, never()).persist(any());
  }

  @Test
  void shouldInsertProfileWhenUserHasNone() {
    var statement = mock(Statement.class, RETURNS_SELF);
    when(statement.execute()).thenReturn(0);
    when(entityManager.createStatement(any(String.class))).thenReturn(statement);
    var userRef = new User();
    when(entityManager.getReference(User.class, "bob")).thenReturn(userRef);

    repository.saveProfile("bob", "Name", "Surname");

    var profile = ArgumentCaptor.forClass(Profile.class);
    verify(entityManager).persist(profile.capture());
    assertEquals("Name", profile.getValue().getName());
    assertEquals("Surname", profile.getValue().getSurname());
    assertSame(userRef, profile.getValue().getUser());
  }

  @Test
  void shouldFindUsersWithoutRoleFilterWhenRolesAreNull() {
    assertEquals(List.of(), findUsers(null));
  }

  @Test
  void shouldFindUsersWithoutRoleFilterWhenRolesAreEmpty() {
    assertEquals(List.of(), findUsers(List.of()));
  }

  @Test
  void shouldFindUsersByRoles() {
    var user = new User();
    TypedQuery<User> query = typedQuery();
    when(query.getResultList()).thenReturn(List.of(user));
    doReturn(query).when(entityManager).createQuery(any(CriteriaQuery.class));

    assertEquals(List.of(user), repository.findUsersByRole(List.of(UserRole.QA_SPECIALIST)));
  }

  private List<User> findUsers(List<UserRole> roles) {
    TypedQuery<User> query = typedQuery();
    when(query.getResultList()).thenReturn(List.of());
    doReturn(query).when(entityManager).createQuery(any(CriteriaQuery.class));
    return repository.findUsersByRole(roles);
  }


  @SuppressWarnings("unchecked")
  private static <T> TypedQuery<T> typedQuery() {
    return mock(TypedQuery.class, RETURNS_SELF);
  }
}
