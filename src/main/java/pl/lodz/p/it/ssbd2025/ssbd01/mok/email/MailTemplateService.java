package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public interface MailTemplateService {
    public String getPasswordResetHtml(Locale locale, String token);
    public String getAccountBlockedHtml(Locale locale, String username);
    public String getAccountUnblockedHtml(Locale locale, String username);

}
