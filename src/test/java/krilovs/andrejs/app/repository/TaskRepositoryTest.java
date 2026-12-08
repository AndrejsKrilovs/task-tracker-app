package krilovs.andrejs.app.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Statement;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaQuery;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.service.task.TaskNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
class TaskRepositoryTest {
  EntityManager entityManager;
  TaskRepository repository;

  @BeforeEach
  void setUp() {
    entityManager = mock(EntityManager.class, RETURNS_DEEP_STUBS);
    repository = new TaskRepository();
    repository.entityManager = entityManager;
  }

  @Test
  void shouldPersistTaskLinkedToUserReferences() {
    var authorRef = new User();
    var assigneeRef = new User();
    when(entityManager.getReference(User.class, "author")).thenReturn(authorRef);
    when(entityManager.getReference(User.class, "assignee")).thenReturn(assigneeRef);

    var task = new Task();
    task.setId(1L);
    task.setUser(user("author"));
    task.setAssignedTo(user("assignee"));

    repository.persistTask(task);

    assertSame(authorRef, task.getUser());
    assertSame(assigneeRef, task.getAssignedTo());
    verify(entityManager).persist(task);
  }

  @Test
  void shouldPersistTaskWithoutUsersWhenUsernamesAreMissing() {
    var task = new Task();
    task.setUser(null);
    task.setAssignedTo(user(" "));

    repository.persistTask(task);

    assertNull(task.getUser());
    assertNull(task.getAssignedTo());
    verify(entityManager).persist(task);
  }

  @Test
  void shouldPersistTaskWhenUsernameIsNull() {
    var task = new Task();
    task.setUser(user(null));

    repository.persistTask(task);

    assertNull(task.getUser());
  }

  @Test
  void shouldReturnEmptyWhenTaskIdIsNull() {
    assertTrue(repository.findTaskById(null).isEmpty());
  }

  @Test
  void shouldFindTaskById() {
    var task = new Task();
    when(entityManager.find(Task.class, 1L)).thenReturn(task);

    assertSame(task, repository.findTaskById(1L).orElseThrow());
  }

  @Test
  void shouldReturnEmptyWhenTaskDoesNotExist() {
    when(entityManager.find(Task.class, 2L)).thenReturn(null);

    assertTrue(repository.findTaskById(2L).isEmpty());
  }

  private Statement statementReturning(int rows) {
    Statement statement = mock(Statement.class, RETURNS_SELF);
    when(statement.execute()).thenReturn(rows);
    when(entityManager.createStatement(any(String.class))).thenReturn(statement);
    return statement;
  }

  @Test
  void shouldIssueSingleUpdateWithVersionGuard() {
    var statement = statementReturning(1);
    var assigneeRef = new User();
    when(entityManager.getReference(User.class, "bob")).thenReturn(assigneeRef);
    var modifiedAt = LocalDateTime.now();

    int updated = repository.updateTask(
      new TaskUpdate(1L, "new title", "new description", TaskStatus.IN_DEVELOPMENT, "bob", modifiedAt, 4L)
    );

    assertEquals(1, updated);
    verify(statement).setParameter("title", "new title");
    verify(statement).setParameter("description", "new description");
    verify(statement).setParameter("status", TaskStatus.IN_DEVELOPMENT);
    verify(statement).setParameter("assignee", assigneeRef);
    verify(statement).setParameter("modifiedAt", modifiedAt);
    verify(statement).setParameter("id", 1L);
    verify(statement).setParameter("version", 4L);
    verify(entityManager, never()).find(any(), any());
  }

  @Test
  void shouldUnassignWhenAssigneeIsBlank() {
    var statement = statementReturning(1);

    repository.updateTask(new TaskUpdate(1L, "title", null, null, " ", LocalDateTime.now(), 1L));

    verify(statement).setParameter("assignee", (User) null);
    verify(entityManager, never()).getReference(any(), any());
  }

  @Test
  void shouldReturnZeroWhenNothingMatched() {
    statementReturning(0);

    assertEquals(0, repository.updateTask(new TaskUpdate(1L, "title", null, null, null, LocalDateTime.now(), 1L)));
  }

  @Test
  void shouldFindTasksByStatusWithPaging() {
    var task = new Task();
    TypedQuery<Task> query = typedQuery();
    when(query.getResultList()).thenReturn(List.of(task));
    doReturn(query).when(entityManager).createQuery(any(CriteriaQuery.class));

    var result = repository.findTasksByStatus(TaskStatus.IN_DEVELOPMENT, 5, 10);

    assertEquals(List.of(task), result);
    verify(query).setParameter("status", TaskStatus.IN_DEVELOPMENT);
    verify(query).setFirstResult(5);
    verify(query).setMaxResults(10);
  }

  @Test
  void shouldCountTasksByStatus() {
    TypedQuery<Long> query = typedQuery();
    when(query.getSingleResult()).thenReturn(7L);
    doReturn(query).when(entityManager).createQuery(any(CriteriaQuery.class));

    assertEquals(7L, repository.countTasksByStatus(TaskStatus.COMPLETED));
  }

  private static Task existingTask() {
    var task = new Task();
    task.setId(1L);
    task.setTitle("old title");
    task.setDescription("old description");
    task.setStatus(TaskStatus.READY_FOR_DEVELOPMENT);
    return task;
  }

  private static User user(String username) {
    var user = new User();
    user.setUsername(username);
    return user;
  }

  @SuppressWarnings("unchecked")
  private static <T> TypedQuery<T> typedQuery() {
    return mock(TypedQuery.class, RETURNS_SELF);
  }
}
