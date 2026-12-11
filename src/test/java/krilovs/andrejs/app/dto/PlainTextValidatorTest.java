package krilovs.andrejs.app.dto;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlainTextValidatorTest {

  PlainTextValidator validator = new PlainTextValidator();

  @ParameterizedTest
  @CsvSource(
    nullValues = "null",
    value = {
        "null,true",
        "Fix login,true",
        "a < b and c > d,true",
        "x<5,true",
        "<script>alert(1)</script>,false",
        "text </b>,false",
        "<!-- hidden -->,false",
        "<?php echo 1 ?>,false"}
  )
  void shouldRejectOnlyMarkup(String value, Boolean valid) {
    Assertions.assertEquals(valid, validator.isValid(value, null));
  }
}
