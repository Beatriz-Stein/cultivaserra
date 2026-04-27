package br.com.cultivaserra.security;

import br.com.cultivaserra.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final String secret;
    private final long expirationMs;

    public JwtService(
            @Value("${APP_JWT_SECRET:sU0vhPNzo0Lha0HOEk61g0n0//luw04RlY2DkqIcI/Ac=}") String secret,
            @Value("${APP_JWT_EXPIRATION_MS:86400000}") long expirationMs) {
        this.secret = secret;
        this.expirationMs = expirationMs;
    }

    public String generateToken(Usuario usuario) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("perfil", usuario.getPerfil().name());
        claims.put("nome", usuario.getNome());

        return buildToken(claims, usuario.getEmail());
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, String username) {
        String extractedUsername = extractUsername(token);
        Date expiration = extractClaim(token, Claims::getExpiration);

        return extractedUsername.equals(username) && !expiration.before(new Date());
    }

    private String buildToken(Map<String, Object> claims, String username) {
        Date now = new Date();

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return resolver.apply(claims);
    }

    private Key getSigningKey() {
        try {
            byte[] keyBytes = Decoders.BASE64.decode(secret);
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception ex) {
            byte[] raw = secret.getBytes(StandardCharsets.UTF_8);
            byte[] padded = new byte[Math.max(raw.length, 32)];

            System.arraycopy(raw, 0, padded, 0, Math.min(raw.length, padded.length));

            return new SecretKeySpec(padded, "HmacSHA256");
        }
    }
}