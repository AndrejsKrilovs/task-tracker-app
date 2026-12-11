package krilovs.andrejs.app.trigger;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import io.quarkus.test.junit.QuarkusTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** Проверяет логику истории на H2: триггер подключается только на время теста, остальные тесты его не видят. */
@QuarkusTest
class TaskHistoryTriggerTest {
  static final String CREATED = "owner,null,READY_FOR_DEVELOPMENT,null";

  @Inject
  EntityManager entityManager;

  @BeforeEach
  @Transactional
  void setUp() {
    clean();
    sql("""
      insert into test.user_table (ut_username, ut_password, ut_role, ut_created_at, ut_updated_at)
      values ('owner', 'x', 'PRODUCT_OWNER', now(), now()), ('dev', 'x', 'SOFTWARE_DEVELOPER', now(), now())
      """);
    sql("alter table test.task_history_table add column if not exists tht_assigned_to_from varchar(30)");
    sql("alter table test.task_history_table add column if not exists tht_assigned_to_to varchar(30)");
    sql(
      "create trigger if not exists test.trg_task_history after insert, update on test.task_table for each row call \""
        + H2TaskHistoryTrigger.class.getName() + "\""
    );
    sql("""
      insert into test.task_table (tt_title, tt_status, tt_created_by, tt_created_at, tt_updated_at, tt_version)
      values ('Title', 'READY_FOR_DEVELOPMENT', 'owner', now(), now(), 0)
      """);
  }

  @AfterEach
  @Transactional
  void tearDown() {
    clean();
    sql("drop trigger if exists test.trg_task_history");
  }

  @Test
  @Transactional
  void shouldWriteHistoryOnInsert() {
    Assertions.assertEquals(List.of(CREATED), history());
  }

  @Transactional
  @ParameterizedTest
  @MethodSource("updates")
  void shouldWriteHistoryOnlyForTrackedFields(String set, List<String> added) {
    sql("update test.task_table set " + set);

    var expected = new ArrayList<>(List.of(CREATED));
    expected.addAll(added);
    Assertions.assertEquals(expected, history());
  }

  static Stream<Arguments> updates() {
    return Stream.of(
      Arguments.of(
        "tt_status = 'IN_DEVELOPMENT', tt_updated_by = 'dev'",
        List.of("dev,READY_FOR_DEVELOPMENT,IN_DEVELOPMENT,null")
      ),
      Arguments.of("tt_status = 'IN_DEVELOPMENT'", List.of("owner,READY_FOR_DEVELOPMENT,IN_DEVELOPMENT,null")),
      Arguments.of("tt_assigned_to = 'dev'", List.of("owner,READY_FOR_DEVELOPMENT,READY_FOR_DEVELOPMENT,dev")),
      Arguments.of("tt_updated_at = now(), tt_version = 1", List.of())
    );
  }

  private List<String> history() {
    var sql = "select tht_changed_by, tht_status_from, tht_status_to, tht_assigned_to_to"
      + " from test.task_history_table order by tht_id";
    return entityManager.createNativeQuery(sql, Object[].class)
      .getResultList()
      .stream()
      .map(row -> row[0] + "," + row[1] + "," + row[2] + "," + row[3])
      .toList();
  }

  private void clean() {
    sql("delete from test.task_history_table");
    sql("delete from test.task_table");
    sql("delete from test.user_table");
  }

  private void sql(String statement) {
    entityManager.createNativeStatement(statement).execute();
  }
}
