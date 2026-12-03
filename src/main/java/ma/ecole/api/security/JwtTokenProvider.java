package ma.ecole.api.security;

import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private static final String ISSUER = "private-eschool";

    private final SecretKey signingKey;
    private final JwtParser parser;
    private final Duration ttl;

    public JwtTokenProvider(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.ttl}") String ttl) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.parser = Jwts.parserBuilder().requireIssuer(ISSUER).setSigningKey(signingKey).build();
        this.ttl = Duration.parse(ttl);
        if (this.ttl.isNegative() || this.ttl.isZero()) {
            throw new IllegalArgumentException("JWT_TTL must be positive");
        }
    }

    public String generateToken(Authentication authentication) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setIssuer(ISSUER)
                .setSubject(authentication.getName())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(ttl)))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromJWT(String token) {
        return parser.parseClaimsJws(token).getBody().getSubject();
    }
}
