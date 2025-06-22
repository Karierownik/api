package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;
@RequestMapping(APPLICATION_CONTEXT + "/auth")
public interface AuthenticationController {

    @Operation(
            summary = "MOK 2 - Authenticate to existing account. Allowed roles: ANONYMOUS"
    )
    @ApiResponse(responseCode = "200", description = "Authentication successful, user logged in",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = MessageOutputDTO.class)),
            headers = {
                    @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie which authenticates the user",
                            schema = @Schema(type = "string", example = AuthConsts.AUTH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;")),
                    @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie with refresh token",
                            schema = @Schema(type = "string", example = AuthConsts.REFRESH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;"))
            })
    @ApiResponse(responseCode = "202", description = "Two-factor authentication is enabled or password change is required",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = MessageOutputDTO.class)),
            headers = @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie authenticating for two-factor authentication or password change"))
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = """
            Unauthorized if:
            - invalid credentials were provided
            - user is blocked
            - user is unverified""", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)),
    extensions = {@Extension(name = "i18n", properties = {
            @ExtensionProperty(name = "key", value = "account.blocked.exception"),
            @ExtensionProperty(name = "key", value = "account.unverified.exception")
    })})
    @ApiResponse(responseCode = "403", description = "Forbidden, user is already authenticated",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)),
    extensions = {@Extension(name = "i18n", properties = {
                    @ExtensionProperty(name = "key", value = "access.denied.exception")
            })})
    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "login", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<MessageOutputDTO> login(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                           @RequestBody @Valid LoginDTO loginDTO, HttpServletRequest request, HttpServletResponse response);

    @Operation(
            summary = "MOK.14 - Logout from the account. Allowed roles: AUTHENTICATED"
    )
    @ApiResponse(responseCode = "204", description = "Logout successful, user logged out",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema()),
            headers = @Header(name = HttpHeaders.SET_COOKIE, description = "Invalidated cookie",
                    schema = @Schema(type = "string", example = AuthConsts.AUTH_COOKIE_NAME + "=; Path=/; Secure; HttpOnly; Expires=Thu, 01 Jan 1970 00:00:00 GMT;")))
    @ApiResponse(responseCode = "401", description = "Unauthorized, user is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class),
    extensions = {@Extension(name = "i18n", properties = {
                    @ExtensionProperty(name = "key", value = "unauthorized")
            })}))
    @PreAuthorize("isAuthenticated()")
    @PostMapping(value = "logout")
    ResponseEntity<Void> logout(HttpServletResponse response);

    @Operation(
            summary = "Authenticate using two-factor authentication"
    )
    @ApiResponse(responseCode = "200", description = "Two-factor authentication successful, user logged in",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = MessageOutputDTO.class)),
            headers = {
            @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie which authenticates the user",
                    schema = @Schema(type = "string", example = AuthConsts.AUTH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;")),
            @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie with refresh token",
                    schema = @Schema(type = "string", example = AuthConsts.REFRESH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;"))
            })
    @ApiResponse(responseCode = "202", description = "Password change is required",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = MessageOutputDTO.class)),
            headers = @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie authenticating for password change",
                    schema = @Schema(type = "string", example = AuthConsts.PASSWORD_CHANGE_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;")))
    @ApiResponse(responseCode = "400", description = "Request body failed validation or two factor cookie absent",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class),
                    extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "login.token.not.found.exception")})}
            ))
    @ApiResponse(responseCode = "401", description = "Invalid two-factor authentication code or two-factor cookie is invalid",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Token has expired",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)),
            extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "token.expired.exception")})})
    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "two-factor", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<MessageOutputDTO> authenticateTwoFactor(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                               @CookieValue(name = AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME, required = false) String loginCookie,
                                               @RequestBody @Valid TwoFactorCodeDTO twoFactorCode,
                                               HttpServletResponse response);


    @Operation(
            summary = "Authenticate using one-time code."
    )
    @ApiResponse(responseCode = "200", description = "Authentication successful, user logged in",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = MessageOutputDTO.class)),
            headers = {
                    @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie which authenticates the user",
                            schema = @Schema(type = "string", example = AuthConsts.AUTH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;")),
                    @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie with refresh token",
                            schema = @Schema(type = "string", example = AuthConsts.REFRESH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;"))
            })
    @ApiResponse(responseCode = "202", description = "Password change is required",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = MessageOutputDTO.class)),
            headers = @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie authenticating for password change",
                    schema = @Schema(type = "string", example = AuthConsts.PASSWORD_CHANGE_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;")))
    @ApiResponse(responseCode = "400", description = "Request body failed validation or one-time code cookie absent",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class),
                    extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "login.token.not.found.exception")})}
            ))
    @ApiResponse(responseCode = "401", description = "Invalid one-time code or one-time code cookie is invalid",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class),
                    extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "invalid.one.time.password")})}))
    @ApiResponse(responseCode = "409", description = "Password has been used before",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)),
            extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "password.have.been.used.before.exception")})})
    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "code-login/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> authenticateUsingOneTimeCode(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                                      @CookieValue(name = AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME, required = false) String loginCookie,
                                                      @RequestBody @Valid OneTimeCodeDTO oneTimeCode,
                                                      HttpServletResponse response);

    @Operation(
            summary ="MOK.3 - Change own password. Allowed roles: ADMIN, MODERATOR, PASSWORD"
    )
    @ApiResponse(responseCode = "204", description = "Password change successful, user logged in",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema()),
            headers = {
                    @Header(name = HttpHeaders.SET_COOKIE, description = "Invalidated cookie",
                            schema = @Schema(type = "string", example = AuthConsts.AUTH_COOKIE_NAME + "=; Path=/; Secure; HttpOnly; Expires=Thu, 01 Jan 1970 00:00:00 GMT;")),
                    @Header(name = HttpHeaders.SET_COOKIE, description = "Invalidated refresh token cookie",
                            schema = @Schema(type = "string", example = AuthConsts.REFRESH_COOKIE_NAME + "=; Path=/; Secure; HttpOnly; Expires=Thu, 01 Jan 1970 00:00:00 GMT;"))
            })
    @ApiResponse(responseCode = "400", description = "Request body failed validation or password change cookie absent",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class),
                    extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "login.token.not.found.exception")})}
            ))
    @ApiResponse(responseCode = "401", description = "Invalid password change cookie or password change cookie is invalid",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Password has been used before",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)),
            extensions = {@Extension(name = "i18n", properties = {@ExtensionProperty(name = "key", value = "password.have.been.used.before.exception")})})
    @PreAuthorize("permitAll()")
    @PostMapping(value = "password-change", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> changePassword(@CookieValue(name = AuthConsts.PASSWORD_CHANGE_COOKIE_NAME, required = false) String passwordChangeCookie,
                                        @RequestBody @Valid AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO,
                                        HttpServletResponse response);

@Operation(
        summary = "Request one-time code for login",
        description = "Requests a one-time code for login using email. The code is sent to the user's email address."
)
    @ApiResponse(responseCode = "202", description = "One-time code sent successfully, user can use it to log in",
            headers = @Header(name = HttpHeaders.SET_COOKIE, description = "Cookie with one-time password",
                    schema = @Schema(type = "string", example = AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME + "=<jwt_token>; Path=/; Secure; HttpOnly; Expires=Sun, 22 Jun 2025 08:15:30 GMT;")))
    @ApiResponse(responseCode = "400", description = "Request body failed validation",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "code-login/request", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> requestOneTimeCode(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                            @RequestBody @Valid LoginWithEmailRequestDTO loginWithEmailRequestDTO, HttpServletResponse response);
}
