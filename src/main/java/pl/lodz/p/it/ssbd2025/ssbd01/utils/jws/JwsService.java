package pl.lodz.p.it.ssbd2025.ssbd01.utils.jws;

import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;

@Service
public interface JwsService {

    boolean validateToken(String token);

    String extractContent(String token);

    TokenType extractTokenType(String token);

    String extractId(String token);

    String extractLogin(String token);

    String generateToken(Token token);
}
