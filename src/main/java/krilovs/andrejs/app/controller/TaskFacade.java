package krilovs.andrejs.app.controller;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import io.quarkus.security.Authenticated;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.dto.TaskListResponse;
import krilovs.andrejs.app.dto.TaskPageRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.dto.TaskUpdateRequest;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.service.ServiceCommandExecutor;
import krilovs.andrejs.app.service.TokenService;
import krilovs.andrejs.app.service.task.CreateTaskCommand;
import krilovs.andrejs.app.service.task.FindTasksCommand;
import krilovs.andrejs.app.service.task.ListAssigneesCommand;
import krilovs.andrejs.app.service.task.UpdateTaskCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApplicationScoped
@Path("/api/v1/task-tracker/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(
  name = "Task API",
  description = "Task operation endpoint"
)
public class TaskFacade {

  @Inject
  ServiceCommandExecutor executor;

  @POST
  @Authenticated
  @Operation(
    summary = "Create task",
    description = "Product owner, business analyst and scrum master create tasks in READY_FOR_DEVELOPMENT"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "201",
          description = "Task created",
          content = @Content(schema = @Schema(implementation = TaskResponse.class))
        ),
        @APIResponse(
          responseCode = "400",
          description = "Body is missing, title is blank or too long, description is too long"
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        ),
        @APIResponse(
          responseCode = "403",
          description = "Only product owner, business analyst and scrum master create tasks"
        ),
        @APIResponse(
          responseCode = "404",
          description = "Assignee or author does not exist"
        )}
  )
  public Response createTask(@Context SecurityContext securityContext,
                             @Valid @NotNull(message = "Request body is required") TaskCreateRequest request) {
    log.info("Requested to create task");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    var result = executor.run(CreateTaskCommand.class, new CreateTaskCommand.Input(jwt.getName(), TokenService.roleOf(jwt), request));
    return Response.status(Response.Status.CREATED).entity(result).build();
  }

  @GET
  @Authenticated
  @Path("/assignees")
  @Operation(
    summary = "Assignees for a task status",
    description = "Users whose roles work with tasks in the status; for users that have a role"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "200",
          description = "Possible assignees, empty when no user has a suitable role",
          content = @Content(
            schema = @Schema(
              type = SchemaType.ARRAY,
              implementation = AssigneeResponse.class
            )
          )
        ),
        @APIResponse(
          responseCode = "400",
          description = "Status is missing"
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        ),
        @APIResponse(
          responseCode = "403",
          description = "The user has no role"
        )}
  )
  public List<AssigneeResponse> listAssignees(@Context SecurityContext securityContext,
                                              @QueryParam("status") @NotNull(message = "Status should be defined") TaskStatus status) {
    log.info("Requested to get users whom to assign task");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    return executor.run(ListAssigneesCommand.class, new ListAssigneesCommand.Input(TokenService.roleOf(jwt), status));
  }

  @GET
  @Authenticated
  @Operation(
    summary = "Tasks by status",
    description = "Page of tasks in the status, newest first. Available for the statuses of the user role"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "200",
          description = "Tasks of the page and the total count in the status",
          content = @Content(schema = @Schema(implementation = TaskListResponse.class))
        ),
        @APIResponse(
          responseCode = "400",
          description = "Status is missing or paging is invalid"
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        ),
        @APIResponse(
          responseCode = "403",
          description = "The status is not available for the role"
        )}
  )
  public TaskListResponse listTasks(@Context SecurityContext securityContext, @Valid @BeanParam TaskPageRequest page) {
    log.info("Requested to get tasks in status {}", page.status());
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    return executor.run(FindTasksCommand.class, new FindTasksCommand.Input(TokenService.roleOf(jwt), page));
  }

  @PUT
  @Authenticated
  @Path("/{id}")
  @Operation(
    summary = "Update task",
    description = "Moves the task along the workflow and changes description and assignee for roles with access to the task; title only for roles that create tasks. Empty fields are kept"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "204",
          description = "Task updated"
        ),
        @APIResponse(
          responseCode = "400",
          description = "Body is invalid or statuses are missing"
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        ),
        @APIResponse(
          responseCode = "403",
          description = "The role has no access to the task status, the status is final or the transition is not allowed"
        ),
        @APIResponse(
          responseCode = "404",
          description = "Task or assignee not found"
        ),
        @APIResponse(
          responseCode = "409",
          description = "Task was changed since the client read it (status or version differs)"
        )}
  )
  public Response updateTask(@Context SecurityContext securityContext,
                             @PathParam("id") Long id,
                             @Valid @NotNull(message = "Request body is required") TaskUpdateRequest request) {
    log.info("Requested to update task {}", id);
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    executor.run(UpdateTaskCommand.class, new UpdateTaskCommand.Input(jwt.getName(), TokenService.roleOf(jwt), id, request));
    return Response.noContent().build();
  }
}
