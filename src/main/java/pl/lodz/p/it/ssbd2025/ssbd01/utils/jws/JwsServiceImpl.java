package pl.lodz.p.it.ssbd2025.ssbd01.utils.jws;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Token;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.TokenType;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.mok.TokenInvalidException;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Date;

@Service
public class JwsServiceImpl implements JwsService {

    @Value("${jws.key}")
    private String secret;

    private String getSecret() {
        return new String(Base64.getDecoder().decode(secret));
    }

    @Override
    public String generateToken(Token token) {
        return JWT.create()
                .withSubject(token.getAccount().getLogin())
                .withClaim("type", token.getTokenType().toString())
                .withClaim("content", token.getContent())
                .withClaim("id", token.getId().toString())
                .withExpiresAt(token.getExpiresAt().toInstant(ZoneOffset.of("+02:00")))
                .sign(Algorithm.HMAC256(getSecret()));
    }

    @Override
    public boolean validateToken(String token) {
        try {
            JWT.require(Algorithm.HMAC256(getSecret()))
                    .build()
                    .verify(token);
        } catch (JWTVerificationException e) {
            throw new TokenInvalidException();
        }
        DecodedJWT decodedJWT = JWT.decode(token);
        return decodedJWT.getExpiresAt().after(Date.from(Instant.now().atZone(ZoneOffset.of("+02:00")).toInstant()));
    }

    @Override
    public String extractContent(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getClaim("content").asString();
    }

    @Override
    public TokenType extractTokenType(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return TokenType.valueOf(jwt.getClaim("type").asString());
    }

    @Override
    public String extractId(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getClaim("id").asString();
    }

    @Override
    public String extractLogin(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getSubject();
    }
}
