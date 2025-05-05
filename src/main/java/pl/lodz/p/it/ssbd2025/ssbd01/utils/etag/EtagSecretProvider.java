package pl.lodz.p.it.ssbd2025.ssbd01.utils.etag;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class EtagSecretProvider {
    private static EtagSecretProvider instance;

    @Value("${secret.key}")
    private String secret;

    public EtagSecretProvider() {
        instance = this;
    }

    public static String getSecret() {
        return instance.secret;
    }
}
