package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.MessageOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;
@RequestMapping(APPLICATION_CONTEXT + "/auth")
public interface AuthenticationController {

    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "login", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<MessageOutputDTO> login(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                           @RequestBody @Valid LoginDTO loginDTO, HttpServletRequest request, HttpServletResponse response);

    @PreAuthorize("isAuthenticated()")
    @PostMapping(value = "logout")
    ResponseEntity<Void> logout(@CookieValue(name = AuthConsts.AUTH_COOKIE_NAME, required = false) String authToken,
                                @CookieValue(name = AuthConsts.AUTH_COOKIE_NAME, required = false) String refreshToken,
                                HttpServletResponse response);

    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "two-factor", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<MessageOutputDTO> authenticateTwoFactor(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                               @CookieValue(name = AuthConsts.TWO_FACTOR_AUTH_COOKIE_NAME, required = false) String loginCookie,
                                               @RequestBody @Valid TwoFactorCodeDTO twoFactorCode,
                                               HttpServletResponse response);

    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "code-login/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> authenticateUsingOneTimeCode(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                                      @CookieValue(name = AuthConsts.ONE_TIME_PASSWORD_AUTH_COOKIE_NAME, required = false) String loginCookie,
                                                      @RequestBody @Valid OneTimeCodeDTO oneTimeCode,
                                                      HttpServletResponse response);

    @PreAuthorize("permitAll()")
    @PostMapping(value = "password-change", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> changePassword(@CookieValue(name = AuthConsts.PASSWORD_CHANGE_COOKIE_NAME, required = false) String passwordChangeCookie,
                                        @RequestBody @Valid AccountChangePasswordByAdminDTO accountChangePasswordByAdminDTO,
                                        HttpServletResponse response);

    @PreAuthorize("isAnonymous()")
    @PostMapping(value = "code-login/request", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> requestOneTimeCode(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                            @RequestBody @Valid LoginWithEmailRequestDTO loginWithEmailRequestDTO, HttpServletResponse response);
}
