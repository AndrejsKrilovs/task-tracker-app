package krilovs.andrejs.app.controller;

import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;
import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.service.ServiceCommandExecutor;
import krilovs.andrejs.app.service.TokenService;
import krilovs.andrejs.app.service.task.CreateTaskCommand;
import krilovs.andrejs.app.service.task.ListAssigneesCommand;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Slf4j
@ApplicationScoped
@Path("/api/v1/task-tracker/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Task API", description = "Task operation endpoint")
public class TaskFacade {
  @Inject ServiceCommandExecutor executor;

  @POST
  @Authenticated
  @Operation(
      summary = "Create task",
      description =
          "Product owner, business analyst and scrum master create tasks in READY_FOR_DEVELOPMENT")
  @APIResponses(
      value = {
        @APIResponse(
            responseCode = "201",
            description = "Task created",
            content = @Content(schema = @Schema(implementation = TaskResponse.class))),
        @APIResponse(
            responseCode = "400",
            description = "Body is missing, title is blank or too long, description is too long"),
        @APIResponse(responseCode = "401", description = "Not logged in or token expired"),
        @APIResponse(
            responseCode = "403",
            description = "Only product owner, business analyst and scrum master create tasks"),
        @APIResponse(responseCode = "404", description = "Assignee or author does not exist")
      })
  public Response createTask(
      @Context SecurityContext securityContext,
      @Valid @NotNull(message = "Request body is required") TaskCreateRequest request) {
    log.info("Requested to create task");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    var result =
        executor.run(
            CreateTaskCommand.class,
            new CreateTaskCommand.Input(jwt.getName(), TokenService.roleOf(jwt), request));
    return Response.status(Response.Status.CREATED).entity(result).build();
  }

  @GET
  @Authenticated
  @Path("/assignees")
  @Operation(
      summary = "Assignees for a task status",
      description = "Users whose roles work with tasks in the status; for roles that create tasks")
  @APIResponses(
      value = {
        @APIResponse(
            responseCode = "200",
            description = "Possible assignees, empty when no user has a suitable role",
            content =
                @Content(
                    schema = @Schema(type = SchemaType.ARRAY, implementation = AssigneeResponse.class))),
        @APIResponse(responseCode = "400", description = "Status is missing"),
        @APIResponse(responseCode = "401", description = "Not logged in or token expired"),
        @APIResponse(
            responseCode = "403",
            description = "Only product owner, business analyst and scrum master assign tasks")
      })
  public List<AssigneeResponse> listAssignees(
      @Context SecurityContext securityContext,
      @QueryParam("status") @NotNull(message = "Status should be defined") TaskStatus status) {
    log.info("Requested to get users whom to assign task");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    return executor.run(
        ListAssigneesCommand.class,
        new ListAssigneesCommand.Input(TokenService.roleOf(jwt), status));
  }
}
