package krilovs.andrejs.app.controller;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

@QuarkusTest
class HealthEndpointTest {
  @Test
  void shouldReportHealthy() {
    RestAssured.get("/q/health").then().statusCode(200).body("status", Matchers.equalTo("UP"));
  }

  @Test
  void shouldExposePrometheusMetrics() {
    RestAssured.get("/q/metrics").then().statusCode(200).body(Matchers.containsString("jvm_"));
  }
}
