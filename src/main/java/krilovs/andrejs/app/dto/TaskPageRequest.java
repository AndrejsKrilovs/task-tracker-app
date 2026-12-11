package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;

import krilovs.andrejs.app.entity.TaskStatus;

public record TaskPageRequest(
    @QueryParam("status")
    @NotNull(message = "Status should be defined")
    TaskStatus status,
    @QueryParam("offset")
    @DefaultValue("0")
    @PositiveOrZero(message = "Offset cannot be negative")
    Integer offset,
    @QueryParam("limit")
    @DefaultValue("5")
    @Min(
      value = 1,
      message = "Limit must be at least 1"
    )
    @Max(
      value = 100,
      message = "Limit must be at most 100"
    )
    Integer limit) {
}
