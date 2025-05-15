package pl.lodz.p.it.ssbd2025.ssbd01.utils.etag;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.preconditionfailed.PreconditionFailedException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/* ZZPJ */
public interface EtagSignature {

    default String obtainEtag() {
        Class<?> clazz = this.getClass();

        if (!clazz.isRecord()) {
            throw new IllegalStateException("This method works only with records.");
        }

        var result = new java.util.HashMap<String, String>();
        for (var component : clazz.getRecordComponents()) {
            if (component.isAnnotationPresent(Etaggable.class)) {
                try {
                    var accessor = component.getAccessor();
                    Object value = accessor.invoke(this);
                    result.put(component.getName(), value.toString());
                } catch (Exception e) {
                    throw new PreconditionFailedException();
                }
            }
        }

        String message = result.toString();
        try {
            String HMAC_SECRET = EtagSecretProvider.getSecret();
            return generateHMACSignature(message, HMAC_SECRET);
        } catch (Exception e) {
            throw new PreconditionFailedException();
        }
    }

    private static String generateHMACSignature(String message, String secret) throws Exception {
        Mac hmacSHA256 = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        hmacSHA256.init(secretKeySpec);
        byte[] signatureBytes = hmacSHA256.doFinal(message.getBytes());
        return Base64.getEncoder().encodeToString(signatureBytes);
    }

}

