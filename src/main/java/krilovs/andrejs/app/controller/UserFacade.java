package krilovs.andrejs.app.controller;

import java.util.List;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import io.quarkus.security.Authenticated;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import io.vertx.core.http.HttpServerRequest;
import krilovs.andrejs.app.dto.ExceptionResponse;
import krilovs.andrejs.app.dto.UserLoginRequest;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.dto.UserUpdateRequest;
import krilovs.andrejs.app.service.ServiceCommandExecutor;
import krilovs.andrejs.app.service.TokenService;
import krilovs.andrejs.app.service.user.CurrentUserCommand;
import krilovs.andrejs.app.service.user.DeleteUserCommand;
import krilovs.andrejs.app.service.user.ListUsersCommand;
import krilovs.andrejs.app.service.user.LoginCommand;
import krilovs.andrejs.app.service.user.LogoutCommand;
import krilovs.andrejs.app.service.user.RegistrationCommand;
import krilovs.andrejs.app.service.user.UpdateUserCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ApplicationScoped
@Path("/api/v1/task-tracker/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(
  name = "User API",
  description = "User operation endpoint"
)
public class UserFacade {

  @Inject
  ServiceCommandExecutor executor;

  @ConfigProperty(name = "app.auth.cookie-secure")
  Boolean cookieSecure;

  @ConfigProperty(name = "smallrye.jwt.new-token.lifespan")
  Integer tokenLifespan;

  @POST
  @PermitAll
  @Path("/register")
  @Operation(
    summary = "New user registration",
    description = "Creates new user with provided credentials"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "201",
          description = "User successfully registered",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = UserResponse.class)
          )
        ),
        @APIResponse(
          responseCode = "400",
          description = "Incorrect user credentials",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ExceptionResponse.class)
          )
        ),
        @APIResponse(
          responseCode = "409",
          description = "User with provided login already exists",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ExceptionResponse.class)
          )
        )}
  )
  public Response registerUser(@Valid @NotNull(message = "Request body is required") UserRegistrationRequest request) {
    log.info("Requested to registrate user");
    var result = executor.run(RegistrationCommand.class, request);
    return Response.status(Response.Status.CREATED).entity(result).build();
  }

  @POST
  @PermitAll
  @Path("/login")
  @Operation(
    summary = "User authentication",
    description = "Authentication user with provided credentials"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "204",
          description = "User successfully logged in, JWT is set in the auth_token cookie"
        ),
        @APIResponse(
          responseCode = "400",
          description = "Incorrect user credentials",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ExceptionResponse.class)
          )
        ),
        @APIResponse(
          responseCode = "401",
          description = "Incorrect username or password",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ExceptionResponse.class)
          )
        ),
        @APIResponse(
          responseCode = "429",
          description = "Too many failed attempts from this address or for this username, try again in 15 minutes",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ExceptionResponse.class)
          )
        )}
  )
  public Response authenticateUser(@Valid @NotNull(message = "Request body is required") UserLoginRequest request, @Context HttpServerRequest http) {
    log.info("Requested to authenticate user");
    var result = executor.run(LoginCommand.class, new LoginCommand.Input(http.remoteAddress().host(), request));
    var cookie = authCookie(result, tokenLifespan);
    return Response.noContent().cookie(cookie).build();
  }

  @GET
  @Path("/me")
  @Authenticated
  @Operation(
    summary = "Current user",
    description = "Returns the user the auth_token cookie belongs to"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "200",
          description = "Current user",
          content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = UserResponse.class)
          )
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        )}
  )
  public UserResponse currentUser(@Context SecurityContext securityContext) {
    return executor.run(CurrentUserCommand.class, (JsonWebToken) securityContext.getUserPrincipal());
  }

  @POST
  @Authenticated
  @Path("/logout")
  @Consumes(MediaType.WILDCARD)
  @Operation(
    summary = "User logout",
    description = "Revokes the token and clears the auth_token cookie"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "204",
          description = "Token revoked, cookie cleared"
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        )}
  )
  public Response logout(@Context SecurityContext securityContext) {
    log.info("Requested to logout");
    executor.run(LogoutCommand.class, (JsonWebToken) securityContext.getUserPrincipal());
    return Response.noContent().cookie(authCookie("", 0)).build();
  }

  @GET
  @Authenticated
  @Operation(
    summary = "List users",
    description = "Managers get all users, other roles get only themselves"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "200",
          description = "Visible users"
        ),
        @APIResponse(
          responseCode = "401",
          description = "Not logged in or token expired"
        )}
  )
  public List<UserResponse> listUsers(@Context SecurityContext securityContext) {
    log.info("Requested to get available users");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    return executor.run(ListUsersCommand.class, new ListUsersCommand.Input(jwt.getName(), TokenService.roleOf(jwt)));
  }

  @PATCH
  @Authenticated
  @Path("/{username}")
  @Operation(
    summary = "Update user",
    description = "Managers update any user and roles, other roles only their own email, name and surname"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "204",
          description = "User updated"
        ),
        @APIResponse(
          responseCode = "400",
          description = "Incorrect data"
        ),
        @APIResponse(
          responseCode = "403",
          description = "No access to this user or role"
        ),
        @APIResponse(
          responseCode = "404",
          description = "User not found"
        )}
  )
  public Response updateUser(@Context SecurityContext securityContext,
                             @PathParam("username") String username,
                             @Valid @NotNull(message = "Request body is required") UserUpdateRequest request) {
    log.info("Requested to update user");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    executor.run(UpdateUserCommand.class, new UpdateUserCommand.Input(jwt.getName(), TokenService.roleOf(jwt), username, request));
    return Response.noContent().build();
  }

  @DELETE
  @Authenticated
  @Path("/{username}")
  @Operation(
    summary = "Delete user",
    description = "Only a product owner deletes any other user"
  )
  @APIResponses(
    value = {
        @APIResponse(
          responseCode = "204",
          description = "User deleted"
        ),
        @APIResponse(
          responseCode = "403",
          description = "Not a product owner or deleting yourself"
        ),
        @APIResponse(
          responseCode = "404",
          description = "User not found"
        ),
        @APIResponse(
          responseCode = "409",
          description = "User has related tasks"
        )}
  )
  public Response deleteUser(@Context SecurityContext securityContext, @PathParam("username") String username) {
    log.info("Requested to delete user");
    var jwt = (JsonWebToken) securityContext.getUserPrincipal();
    executor.run(DeleteUserCommand.class, new DeleteUserCommand.Input(jwt.getName(), TokenService.roleOf(jwt), username));
    return Response.noContent().build();
  }

  private NewCookie authCookie(String value, Integer maxAge) {
    return new NewCookie.Builder("auth_token")
      .value(value)
      .path("/")
      .httpOnly(true)
      .secure(cookieSecure)
      .sameSite(NewCookie.SameSite.STRICT)
      .maxAge(maxAge)
      .build();
  }
}
