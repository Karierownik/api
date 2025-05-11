package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import lombok.AllArgsConstructor;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@AllArgsConstructor
@Service
public class MailTemplateServiceImpl implements MailTemplateService {

    private ResourceBundleMessageSource emailMessageSource;

    private SpringTemplateEngine thymeleafTemplateEngine;

    private String getHtmlBodyFromTemplate(Map<String, Object> model, String templateName, Locale locale) {
        Context thymeleafContext = new Context();
        thymeleafContext.setVariables(model);
        thymeleafContext.setLocale(locale);
        return thymeleafTemplateEngine.process(templateName, thymeleafContext);
    }

    @Override
    public String getPasswordResetHtml(Locale locale, String token) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("resetUrl", "https://team-1.proj-sum.it.p.lodz.pl/reset-password?token=" + token);
        return getHtmlBodyFromTemplate(templateModel,"reset-password.html",locale);
    }

    @Override
    public String getAccountBlockedHtml(Locale locale, String username) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("username", username);
        return getHtmlBodyFromTemplate(templateModel,"user-blocked.html",locale);
    }

    @Override
    public String getAccountUnblockedHtml(Locale locale, String username) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("username", username);
        return getHtmlBodyFromTemplate(templateModel,"user-unblocked.html",locale);
    }

    @Override
    public String getRoleAddToAccountHtml(Locale locale, String login, String roleName) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("login", login);
        templateModel.put("roleName", roleName);
        return getHtmlBodyFromTemplate(templateModel, "add-role-to-account.html", locale);
    }

    @Override
    public String getRoleRemoveFromAccountHtml(Locale locale, String login, String roleName) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("login", login);
        templateModel.put("roleName", roleName);
        return getHtmlBodyFromTemplate(templateModel, "remove-role-from-account.html", locale);
    }

    @Override
    public String getAccountTemporaryBlockedHtml(Locale locale, String username, LocalDateTime blockedTill) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("username", username);
        templateModel.put("blockedTill", blockedTill.toString());
        return getHtmlBodyFromTemplate(templateModel, "user-temporary-blocked.html", locale);
    }

    @Override
    public String getAccountTemporaryUnblockedHtml(Locale locale, String username) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("username", username);
        return getHtmlBodyFromTemplate(templateModel, "user-temporary-unblocked.html", locale);
    }

    @Override
    public String getAccountRemovedHtml(Locale locale, String login) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("login", login);
        return getHtmlBodyFromTemplate(templateModel, "account-removed.html", locale);
    }

    @Override
    public String getAccountCreatedVerificationHtml(Locale locale, String token) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("verificationUrl", "https://team-1.proj-sum.it.p.lodz.pl/verify-email?tokenId=" + token);
        return getHtmlBodyFromTemplate(templateModel, "account-created-verification.html", locale);
    }

    @Override
    public String getAccountCreatedInfoHtml(Locale locale, String login, String password, String firstName, String lastName) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("firstName", firstName);
        templateModel.put("lastName", lastName);
        templateModel.put("login", login);
        templateModel.put("password", password);
        return getHtmlBodyFromTemplate(templateModel, "account-created-info.html", locale);
    }

    @Override
    public String getEmailUpdateHtml(Locale locale, String token) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("emailUpdateUrl", "https://team-1.proj-sum.it.p.lodz.pl/update-email?tokenId=" + token);
        return getHtmlBodyFromTemplate(templateModel, "email-update.html", locale);
    }

    @Override
    public String getEmailRevokeHtml(Locale locale, String token) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("emailRevokeUrl", "https://team-1.proj-sum.it.p.lodz.pl/revoke-email-update?tokenId=" + token);
        return getHtmlBodyFromTemplate(templateModel, "email-revoke.html", locale);
    }

    @Override
    public String getAccountActivatedHtml(Locale locale) {
        Map<String, Object> templateModel = new HashMap<>();
        return getHtmlBodyFromTemplate(templateModel, "account-activated.html", locale);
    }
    
    @Override
    public String getAccountEmailUpdatedInfoHtml(String newEmail, Locale locale) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("newEmail", newEmail);
        return getHtmlBodyFromTemplate(templateModel, "account-email-updated-info.html", locale);
    }

    @Override
    public String getPasswordChangeHtml(Locale locale, String login, String password) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("login", login);
        templateModel.put("password", password);
        templateModel.put("loginUrl", "https://team-1.proj-sum.it.p.lodz.pl/login");
        return getHtmlBodyFromTemplate(templateModel, "password-change.html", locale);
    }

    @Override
    public String getAdministratorLoginHtml(Locale locale, String ipAddress) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("ip", ipAddress);
        return getHtmlBodyFromTemplate(templateModel, "administrator-login.html", locale);
    }

    @Override
    public String get2FAuthenticationCodeHtml(Locale locale, String code) {
        Map<String, Object> templateModel = new HashMap<>();
        templateModel.put("code", code);
        return getHtmlBodyFromTemplate(templateModel, "2fa-code.html", locale);
    }
}
