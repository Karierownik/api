package pl.lodz.p.it.ssbd2025.ssbd01.unit.mok.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenExpiredException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.TokenNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.TokenRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations.TokenServiceImpl;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.schedulers.SchedulerService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    private final Account account = new Account("janek", "P@ssw0rd!", "email@wopp.kp", "Janek", "Kowalski", "PL");
    Token tokenActivation = new Token(TokenType.VERIFY_ACCOUNT, account, LocalDateTime.now().plusHours(ApplicationConsts.EMAIL_VERIFICATION_TOKEN_EXPIRATION_HOURS));
    Token tokenTwoFactorAuth = new Token(TokenType.TWO_FACTOR_AUTH, account, LocalDateTime.now().plusMinutes(ApplicationConsts.TWO_FACTOR_AUTH_TOKEN_EXPIRATION_MINUTES));
    Token tokenGetByType = new Token(TokenType.CHANGE_EMAIL, account, LocalDateTime.now().plusMinutes(ApplicationConsts.EMAIL_CHANGE_TOKEN_EXPIRATION_MINUTES));
    Token expiredToken = new Token(TokenType.CHANGE_EMAIL, account, LocalDateTime.now().minusMinutes(5));

    @Mock
    private TokenRepository tokenRepository;
    @Mock
    private MailService mailService;
    @Mock
    private SchedulerService schedulerService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private TokenServiceImpl tokenService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(tokenActivation, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(tokenTwoFactorAuth, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(tokenGetByType, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(expiredToken, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(account, "id", UUID.randomUUID());
    }

    @Test
    void shouldCreateActivationToken() {
        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Locale> localeCaptor = ArgumentCaptor.forClass(Locale.class);
        ArgumentCaptor<String> encodedTokenId = ArgumentCaptor.forClass(String.class);

        when(tokenRepository.save(any(Token.class))).thenReturn(tokenActivation);

        tokenService.createActivationToken(account);

        verify(tokenRepository).save(tokenCaptor.capture());
        Token savedToken = tokenCaptor.getValue();

        assertEquals(TokenType.VERIFY_ACCOUNT, savedToken.getTokenType());
        assertEquals(account, savedToken.getAccount());
        assertTrue(savedToken.getExpiresAt().isAfter(LocalDateTime.now()));

        verify(mailService).sendAccountCreatedVerificationMail(emailCaptor.capture(), localeCaptor.capture(), encodedTokenId.capture());

        verify(schedulerService, times(2)).schedule(any(Runnable.class), any(Instant.class));
    }

    @Test
    void shouldCreateTwoFactorAuthToken() {
        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Locale> localeCaptor = ArgumentCaptor.forClass(Locale.class);

        String code = "12345678";
        String encodedCode = "encodedCode";

        when(passwordEncoder.encode(anyString())).thenReturn(encodedCode);
        when(tokenRepository.save(any(Token.class))).thenReturn(tokenTwoFactorAuth);


        tokenService.createTwoFactorAuthToken(account, code);

        verify(tokenRepository).save(tokenCaptor.capture());
        Token savedToken = tokenCaptor.getValue();

        assertEquals(TokenType.TWO_FACTOR_AUTH, savedToken.getTokenType());
        assertEquals(account, savedToken.getAccount());
        assertEquals(encodedCode, savedToken.getContent());
        assertTrue(savedToken.getExpiresAt().isAfter(LocalDateTime.now()));

        verify(mailService).send2FAuthenticationCodeMail(emailCaptor.capture(), localeCaptor.capture(), eq(code));
    }

    @Test
    void shouldGetValidTokenOfType() {
        when(tokenRepository.findByIdAndTokenType(tokenGetByType.getId(), tokenGetByType.getTokenType()))
                .thenReturn(Optional.ofNullable(tokenGetByType));

        Token result = tokenService.getValidTokenOfType(tokenGetByType.getId(), tokenGetByType.getTokenType());

        assertEquals(tokenGetByType, result);

    }

    @Test
    void shouldNotGetValidTokenOfType_TokenExpired() {
        when(tokenRepository.findByIdAndTokenType(expiredToken.getId(), expiredToken.getTokenType()))
                .thenReturn(Optional.of(expiredToken));


        assertThrows(TokenExpiredException.class, () ->
                tokenService.getValidTokenOfType(expiredToken.getId(), expiredToken.getTokenType())
        );
    }

    @Test
    void shouldNotGetValidTokenOfType_TokenNotFound() {
        UUID tokenId = UUID.randomUUID();

        when(tokenRepository.findByIdAndTokenType(tokenId, TokenType.CHANGE_EMAIL))
                .thenReturn(Optional.empty());

        assertThrows(TokenNotFoundException.class, () ->
                tokenService.getValidTokenOfType(tokenId, TokenType.CHANGE_EMAIL)
        );
    }

}
