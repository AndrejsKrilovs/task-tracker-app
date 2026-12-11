package krilovs.andrejs.app.repository;

import org.hibernate.exception.ConstraintViolationException;

/** Отличает нарушение ограничения БД (unique, foreign key) от прочих сбоев: только его можно объяснить клиенту. */
public final class PersistenceErrors {

  private PersistenceErrors() {
  }

  public static boolean isConstraintViolation(Throwable error) {
    for (var cause = error; cause != null; cause = cause.getCause()) {
      if (cause instanceof ConstraintViolationException) {
        return true;
      }
    }
    return false;
  }
}
