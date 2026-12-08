package krilovs.andrejs.app.controller;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import krilovs.andrejs.app.config.ConfigConstants;
import krilovs.andrejs.app.dto.AvailableUserResponse;
import krilovs.andrejs.app.dto.ExceptionResponse;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.dto.UserProfileRequest;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.dto.UserRoleRequest;
import krilovs.andrejs.app.service.JwtService;
import krilovs.andrejs.app.service.ServiceCommandExecutor;
import krilovs.andrejs.app.service.user.AssignRoleCommand;
import krilovs.andrejs.app.service.user.CurrentUserCommand;
import krilovs.andrejs.app.service.user.ListUsersCommand;
import krilovs.andrejs.app.service.user.LoginCommand;
import krilovs.andrejs.app.service.user.LogoutCommand;
import krilovs.andrejs.app.service.user.RegistrationCommand;
import krilovs.andrejs.app.service.user.UpdateProfileCommand;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Slf4j
@ApplicationScoped
@Path("/api/v1/task-tracker/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "User API", description = "User operation endpoint")
public class UserFacade {

  @Inject
  ServiceCommandExecutor executor;

  @Inject
  JwtService jwtService;

  @POST
  @PermitAll
  @Path("/register")
  @Operation(summary = "New user registration", description = "Creates new user with provided credentials")
  @APIResponses(value = {
    @APIResponse(responseCode = "201", description = "User successfully registered",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
    @APIResponse(responseCode = "400", description = "Incorrect user credentials",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = ExceptionResponse.class))),
    @APIResponse(responseCode = "409", description = "User with provided login already exists",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = ExceptionResponse.class)))
  })
  public Response registerUser(@Valid UserRegistrationRequest request) {
    log.info("Requested to create user");
    UserResponse result = executor.run(RegistrationCommand.class, request);
    log.info("Successfully registered user with status '{}'", Response.Status.CREATED);
    return Response.status(Response.Status.CREATED).entity(result).build();
  }

  @POST
  @PermitAll
  @Path("/login")
  @Operation(summary = "User authentication", description = "Authentication user with provided credentials")
  @APIResponses(value = {
    @APIResponse(responseCode = "200", description = "User logged in successfully",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
    @APIResponse(responseCode = "400", description = "Incorrect user credentials",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = ExceptionResponse.class))),
    @APIResponse(responseCode = "401", description = "Authorization failed, incorrect credentials",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = ExceptionResponse.class)))
  })
  public Response login(@Valid UserLoginRequest request) {
    log.info("Requested for login");
    UserResponse result = executor.run(LoginCommand.class, request);
    String generatedToken = jwtService.generateToken(result);
    log.info("Successfully logged in with status '{}'", Response.Status.OK);
    return Response.status(Response.Status.OK).entity(result)
      .header(
        HttpHeaders.SET_COOKIE,
        ConfigConstants.COOKIE_STRING_AFTER_LOGIN.formatted(ConfigConstants.AUTH_TOKEN, generatedToken)
      )
      .build();
  }

  @GET
  @Authenticated
  @Path("/logout")
  @Operation(summary = "User logout", description = "Logging out from system")
  @APIResponses(value = {
    @APIResponse(responseCode = "200", description = "User logged out from system"),
    @APIResponse(responseCode = "401", description = "Unauthorized user")
  })
  public Response logout(@Context SecurityContext securityContext) {
    String username = securityContext.getUserPrincipal().getName();
    log.info("Requested for logout");

    executor.run(LogoutCommand.class, username);
    log.info("Successfully logged out with status '{}'", Response.Status.OK);
    return Response.status(Response.Status.OK)
      .header(
        HttpHeaders.SET_COOKIE,
        ConfigConstants.COOKIE_STRING_BEFORE_LOGOUT.formatted(ConfigConstants.AUTH_TOKEN)
      )
      .build();
  }

  @PUT
  @Authenticated
  @Path("/profile")
  @Operation(summary = "Update user profile", description = "Updating user profile")
  @APIResponses(value = {
    @APIResponse(responseCode = "202", description = "User profile successfully updated",
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
    @APIResponse(responseCode = "400", description = "Incorrect user credentials",
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = ExceptionResponse.class))),
    @APIResponse(responseCode = "401", description = "Unauthorized user")
  })
  public Response updateProfile(@Context SecurityContext securityContext, @Valid UserProfileRequest request) {
    String username = securityContext.getUserPrincipal().getName();
    log.info("Requested for update profile");
    // The target user is always the authenticated one; username from the request body is ignored.
    UserProfileRequest ownRequest = new UserProfileRequest(
      username, request.name(), request.surname(), request.password(), request.email()
    );
    UserResponse result = executor.run(UpdateProfileCommand.class, ownRequest);
    log.info("Successfully updated profile with status '{}'", Response.Status.ACCEPTED);
    // Re-issue the token so a changed role takes effect immediately instead of staying stale until expiry
    String refreshedToken = jwtService.generateToken(result);
    return Response.status(Response.Status.ACCEPTED).entity(result)
      .header(
        HttpHeaders.SET_COOKIE,
        ConfigConstants.COOKIE_STRING_AFTER_LOGIN.formatted(ConfigConstants.AUTH_TOKEN, refreshedToken)
      )
      .build();
  }

  @GET
  @Authenticated
  @Path("/me")
  @Operation(
    summary = "Current user",
    description = "Returns the authenticated user from the database. If the stored role differs from the role in the token, "
      + "a fresh token cookie is issued so role changes take effect without logging in again"
  )
  @APIResponses(value = {
    @APIResponse(responseCode = "200", description = "Current user",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
    @APIResponse(responseCode = "401", description = "Not authenticated")
  })
  public Response me(@Context SecurityContext securityContext) {
    String username = securityContext.getUserPrincipal().getName();
    UserResponse result = executor.run(CurrentUserCommand.class, username);

    Response.ResponseBuilder response = Response.ok(result);
    if (result.role() != jwtService.getRole()) {
      log.info("Role changed since the token was issued, refreshing token");
      response.header(
        HttpHeaders.SET_COOKIE,
        ConfigConstants.COOKIE_STRING_AFTER_LOGIN.formatted(ConfigConstants.AUTH_TOKEN, jwtService.generateToken(result))
      );
    }
    return response.build();
  }

  @GET
  @RolesAllowed("PRODUCT_OWNER")
  @Operation(summary = "List users", description = "Lists all users with their roles. Product owners only")
  @APIResponses(value = {
    @APIResponse(responseCode = "200", description = "All users",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = AvailableUserResponse.class))),
    @APIResponse(responseCode = "401", description = "Unauthorized user"),
    @APIResponse(responseCode = "403", description = "Only product owners can list users")
  })
  public Response listUsers() {
    return Response.ok(executor.run(ListUsersCommand.class, null)).build();
  }

  @PUT
  @RolesAllowed("PRODUCT_OWNER")
  @Path("/{username}/role")
  @Operation(summary = "Assign user role", description = "Changes the role of another user. Product owners only")
  @APIResponses(value = {
    @APIResponse(responseCode = "200", description = "Role assigned",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
    @APIResponse(responseCode = "400", description = "Incorrect role",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = ExceptionResponse.class))),
    @APIResponse(responseCode = "403", description = "Not a product owner, or attempt to change own role"),
    @APIResponse(responseCode = "404", description = "User not found")
  })
  public Response assignRole(@Context SecurityContext securityContext,
                             @PathParam("username") String username,
                             @Valid UserRoleRequest request) {
    String actor = securityContext.getUserPrincipal().getName();
    log.info("Requested to change role to '{}'", request.role());
    UserResponse result = executor.run(AssignRoleCommand.class, new AssignRoleCommand.Input(actor, username, request.role()));
    return Response.ok(result).build();
  }
}
