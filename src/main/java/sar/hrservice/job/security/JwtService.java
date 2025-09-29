package sar.hrservice.job.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import sar.hrservice.job.model.Employer;
import sar.hrservice.job.model.Role;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Component
public class JwtService {

    @Value("${jwt.secret}") // Fetch secret from application.properties or env variable
    private String secretKey;

    @Value("${jwt.expiration}") // Token expiration from properties
    private long jwtExpirationMs;

    /**
     * Generates a JWT token for a given user with additional claims (like roles).
     * @param userDetails The user details for whom to generate the token.
     * @param userId The UUID of the user.
     * @param role The role of the user (USER, ADMIN, EMPLOYER).
     * @return The generated JWT token.
     */
    public String generateToken(UserDetails userDetails, UUID userId, Role role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", userId.toString());
        claims.put("role", role.name());

        if (role == Role.EMPLOYER && userDetails instanceof CustomUserDetails customUserDetails) {
            Employer employer = customUserDetails.getEmployer();
            if (employer != null && employer.getCompany() != null) {
                claims.put("companyId", employer.getCompany().getCompanyId().toString());
            }
        }

        return createToken(claims, userDetails.getUsername());
    }


    /**
     * Creates a JWT token with claims and subject.
     * @param claims Additional claims.
     * @param username The username for whom the token is created.
     * @return The generated JWT token.
     */
    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs)) // Configurable expiration
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the username from a JWT token.
     * @param token The JWT token.
     * @return The username extracted from the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractUserId(String token) { 
        return extractClaim(token, claims -> claims.get("id", String.class)); // ✅ Extract userId (UUID)
    }

    public String extractUserRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class); // Ensure "role" is correctly set in token
    }


    /**
     * Extracts expiration date from a JWT token.
     * @param token The JWT token.
     * @return The expiration date.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts a specific claim from the JWT token.
     * @param token The JWT token.
     * @param claimsResolver A function to extract the claim.
     * @return The extracted claim.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses JWT token and extracts all claims.
     * @param token The JWT token.
     * @return The claims inside the token.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Checks if the JWT token is expired.
     * @param token The JWT token.
     * @return True if expired, false otherwise.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validates a JWT token against user details.
     * @param token The JWT token.
     * @param userDetails The user details.
     * @return True if the token is valid, false otherwise.
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Gets the signing key for JWT.
     * @return The key used for signing.
     */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
}
