package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import org.springframework.stereotype.Service;

@Service
public interface MailService {
    void sendPasswordResetMail(String to, String token);
}
