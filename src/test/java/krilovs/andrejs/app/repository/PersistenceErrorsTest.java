package krilovs.andrejs.app.repository;

import java.sql.SQLException;

import jakarta.persistence.PersistenceException;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PersistenceErrorsTest {

  ConstraintViolationException violation = new ConstraintViolationException("fk", new SQLException("fk"), "fk");

  @Test
  void shouldRecogniseConstraintViolationDirectlyAndAsCause() {
    Assertions.assertTrue(PersistenceErrors.isConstraintViolation(violation));
    Assertions.assertTrue(PersistenceErrors.isConstraintViolation(new PersistenceException("wrapped", violation)));
  }

  @Test
  void shouldNotTreatOtherFailuresAsConstraintViolation() {
    Assertions.assertFalse(PersistenceErrors.isConstraintViolation(new PersistenceException("connection lost")));
  }
}
