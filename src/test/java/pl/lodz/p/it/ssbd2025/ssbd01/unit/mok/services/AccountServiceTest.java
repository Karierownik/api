package pl.lodz.p.it.ssbd2025.ssbd01.unit.mok.services;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.TokenAlreadyUsedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.LastRoleRemovalException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.AccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.mok.RoleNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.MOKAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.dao.RoleRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.email.MailService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.api.TokenService;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.service.implementations.AccountServiceImpl;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private MOKAccountRepository accountRepository;

    @Mock
    private MailService mailService;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account admin = new Account("admin", "P@ssw0rd!", "admin@gmail.com", "Admin", "Admin", "PL");
    private Role adminRole = new Role(RoleName.ADMIN);

    private Token token = new Token(TokenType.VERIFY_ACCOUNT, admin, LocalDateTime.now().plusMinutes(30));


    @BeforeEach
    void setUp() {
        // Initialize mocks and any other setup needed before each test
        ReflectionTestUtils.setField(token, "id", UUID.randomUUID());
        ReflectionTestUtils.setField(admin, "id", UUID.randomUUID());
        admin.getRoles().add(adminRole);
    }

    @Test
    void shouldCreateAccountWithRolesTest() {

        ArgumentCaptor<String> email = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Locale> lang = ArgumentCaptor.forClass(Locale.class);
        ArgumentCaptor<String> login = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> password = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> firstName = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> lastName = ArgumentCaptor.forClass(String.class);

        when(roleRepository.findByRoleName(RoleName.ADMIN)).thenReturn(Optional.ofNullable(adminRole));
        when(passwordEncoder.encode(any(String.class))).thenReturn(admin.getPasswordHash());
        when(accountRepository.saveAndFlush(any(Account.class))).thenReturn(admin);

        Account createdAccount = accountService.createAccountWithRoles(admin, Set.of(RoleName.ADMIN));
        verify(mailService).sendAccountCreatedInfoMail(email.capture(), lang.capture(), login.capture(),
                password.capture(), firstName.capture(), lastName.capture());

        Assertions.assertEquals(email.getValue(), createdAccount.getEmail());
        Assertions.assertEquals(lang.getValue(), Locale.forLanguageTag(createdAccount.getLanguage()));
        Assertions.assertEquals(email.getValue(), createdAccount.getEmail());
        Assertions.assertEquals(email.getValue(), createdAccount.getEmail());
        Assertions.assertEquals(email.getValue(), createdAccount.getEmail());
        Assertions.assertEquals(email.getValue(), createdAccount.getEmail());
        Assertions.assertEquals(createdAccount.getRoles(), Set.of(adminRole));
    }

    @Test
    void shouldNotCreateAccountWithRoles_RoleNotFound() {
        when(roleRepository.findByRoleName(RoleName.ADMIN)).thenThrow(RoleNotFoundException.class);
        assertThrows(RoleNotFoundException.class, ()-> accountService.createAccountWithRoles(admin, Set.of(RoleName.ADMIN)));
    }


    @Test
    void shouldVerifyEmailTest() {
        admin.setVerified(false);
        when(tokenService.getValidTokenOfType(token.getId(), TokenType.VERIFY_ACCOUNT)).thenReturn(token);
        ArgumentCaptor<UUID> tokenId = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<TokenType> tokenType = ArgumentCaptor.forClass(TokenType.class);

        accountService.verifyEmail(token.getId());

        verify(tokenService).getValidTokenOfType(tokenId.capture(), tokenType.capture());
        verify(accountRepository).saveAndFlush(any(Account.class));
        verify(tokenService).delete(token);
    }

    @Test
    void shouldNotVerifyEmail_AccountAlreadyVerified() {
        admin.setVerified(true);
        when(tokenService.getValidTokenOfType(token.getId(), TokenType.VERIFY_ACCOUNT)).thenReturn(token);
        assertThrows(TokenAlreadyUsedException.class, () -> {
            accountService.verifyEmail(token.getId());
        });
    }


    @Test
    void shouldRemoveRoleFromAccount() {
        Role candiateRole = new Role(RoleName.CANDIDATE);
        admin.getRoles().add(candiateRole);
        assertEquals(2, admin.getRoles().size());
        when(roleRepository.findByRoleName(candiateRole.getRoleName())).thenReturn(Optional.of(candiateRole));
        when(accountRepository.findById(admin.getId())).thenReturn(Optional.of(admin));

        accountService.removeRoleFromAccount(admin.getId(), candiateRole.getRoleName());

        verify(accountRepository).saveAndFlush(admin);
        Assertions.assertFalse(admin.getRoles().contains(candiateRole));
    }

    @Test
    void shouldNotRemoveRoleFromAccount_LastRoleRemovalException() {
        assertEquals(1, admin.getRoles().size());
        when(roleRepository.findByRoleName(adminRole.getRoleName())).thenReturn(Optional.of(adminRole));
        when(accountRepository.findById(admin.getId())).thenReturn(Optional.of(admin));
        assertThrows(LastRoleRemovalException.class,
                () ->accountService.removeRoleFromAccount(admin.getId(), adminRole.getRoleName()));
    }

    @Test
    void shouldNotRemoveRoleFromAccount_AccountNotFoundException() {
        assertEquals(1, admin.getRoles().size());
        when(roleRepository.findByRoleName(adminRole.getRoleName())).thenReturn(Optional.of(adminRole));
        when(accountRepository.findById(admin.getId())).thenThrow(AccountNotFoundException.class);
        assertThrows(AccountNotFoundException.class,
                () ->accountService.removeRoleFromAccount(admin.getId(), adminRole.getRoleName()));
    }

    @Test
    void accountShouldFailValidationWhenPasswordHashIsBlank() {
        Account account = new Account();
        account.setLogin("validLogin");
        account.setPasswordHash("   "); // <- błąd
        account.setFirstName("John");
        account.setLastName("Doe");
        account.setEmail("john.doe@example.com");
        account.setLanguage("en");
        account.setRoles(Set.of(new Role(RoleName.CANDIDATE)));
        account.setOldPasswordHashes(Set.of("somePreviousHash"));

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<Account>> violations = validator.validate(account);

        Assertions.assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("passwordHash")));
    }
}
