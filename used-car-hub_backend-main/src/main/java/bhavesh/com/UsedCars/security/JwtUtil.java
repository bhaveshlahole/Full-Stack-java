package bhavesh.com.UsedCars.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final SecretKey key;
	private final long expiryMs;

	public JwtUtil(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.expiry-ms}") long expiryMs) {
		this.key = Keys.hmacShaKeyFor(secret.getBytes());
		this.expiryMs = expiryMs;
	}

	public String generateToken(int userId, String email, String role) {
		Date now = new Date();
		return Jwts.builder()
				.subject(String.valueOf(userId))
				.claim("email", email)
				.claim("role", role)
				.issuedAt(now)
				.expiration(new Date(now.getTime() + expiryMs))
				.signWith(key)
				.compact();
	}

	public Claims parseToken(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}