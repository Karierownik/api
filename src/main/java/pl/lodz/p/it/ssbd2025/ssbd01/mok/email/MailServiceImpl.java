package pl.lodz.p.it.ssbd2025.ssbd01.mok.email;

import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    //todo move strings to internationalized const's
    @Override
    public void sendPasswordResetMail(String to, String token) {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);
        String subject = "Password Reset Request";
        String body =
                "<p>To reset your password, please click the link below:</p>" +
                        "<a href=\"https://team-1.proj-sum.it.p.lodz.pl/reset-password?token=" + token + "\">Reset Password</a>" +
                        "<p>If you did not request a password reset, please ignore this email.</p>";
        try {
            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setFrom("team-1.proj-sum@it.p.lodz.pl");
            mimeMessageHelper.setSubject(subject);
            mimeMessageHelper.setText(body, true);
            mailSender.send(mimeMessage);
        } catch (Exception e) { //todo manage mail errors
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
