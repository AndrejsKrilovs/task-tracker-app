package krilovs.andrejs.app.trigger;

import java.sql.Clob;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.h2.api.Trigger;

/** Копия триггера PostgreSQL `fn_task_history` (миграция 006) для H2: пишет историю при вставке и изменении задачи. */
public class H2TaskHistoryTrigger implements Trigger {
  private static final List<String> TRACKED = List.of("tt_title", "tt_description", "tt_status", "tt_assigned_to");

  private static final String INSERT = """
    insert into test.task_history_table (
      tht_task_id, tht_changed_by, tht_title_from, tht_title_to, tht_description_from, tht_description_to,
      tht_status_from, tht_status_to, tht_assigned_to_from, tht_assigned_to_to,
      tht_created_at, tht_updated_at, tht_version)
    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, current_timestamp, current_timestamp, 0)
    """;

  private final List<String> columns = new ArrayList<>();

  @Override
  public void init(Connection conn, String schemaName, String triggerName, String tableName, boolean before, int type)
    throws SQLException {
    var sql = "select column_name from information_schema.columns where table_schema = ? and table_name = ?"
      + " order by ordinal_position";
    try (var statement = conn.prepareStatement(sql)) {
      statement.setString(1, schemaName);
      statement.setString(2, tableName);
      try (var result = statement.executeQuery()) {
        while (result.next()) {
          columns.add(result.getString(1).toLowerCase());
        }
      }
    }
  }

  @Override
  public void fire(Connection conn, Object[] oldRow, Object[] newRow) throws SQLException {
    if (!isChanged(oldRow, newRow)) {
      return;
    }
    var createdBy = value(newRow, "tt_created_by");
    var changedBy = oldRow == null ? createdBy : Objects.requireNonNullElse(value(newRow, "tt_updated_by"), createdBy);
    try (var statement = conn.prepareStatement(INSERT)) {
      statement.setObject(1, value(newRow, "tt_id"));
      statement.setObject(2, changedBy);
      var index = 3;
      for (var column : TRACKED) {
        statement.setObject(index++, value(oldRow, column));
        statement.setObject(index++, value(newRow, column));
      }
      statement.execute();
    }
  }

  private boolean isChanged(Object[] oldRow, Object[] newRow) throws SQLException {
    for (var column : TRACKED) {
      if (!Objects.equals(value(oldRow, column), value(newRow, column))) {
        return true;
      }
    }
    return oldRow == null;
  }

  private Object value(Object[] row, String column) throws SQLException {
    if (row == null) {
      return null;
    }
    var value = row[columns.indexOf(column)];
    return value instanceof Clob clob ? clob.getSubString(1, (int) clob.length()) : value;
  }
}
