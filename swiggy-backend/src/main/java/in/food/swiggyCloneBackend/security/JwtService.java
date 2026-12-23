package in.food.swiggyCloneBackend.security;


import in.food.swiggyCloneBackend.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;

    private static final long EXPIRATION_TIME=2*60*60*1000;

    public JwtService(
            @Value("${app.jwt.secret}") String secret){
        this.key= Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generateToken(Long userId, Role role){

            return Jwts.builder()
                    .subject(userId.toString())
                    .claim("role",role.name())
                    .issuedAt(new Date())
                    .expiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
                    .signWith(key,Jwts.SIG.HS256)
                    .compact();
    }

    private Claims extractClaims(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long extractUserId(String token){
        return Long.parseLong(
                extractClaims(token).getSubject()
        );
    }

    public Role extractRole(String token){
        return Role.valueOf(extractClaims(token).get("role",String.class));
    }

    public boolean validateToken(String token){
        try{
            extractClaims(token);
            extractUserId(token);
            extractRole(token);
            return true;
        }
        catch (JwtException | IllegalArgumentException e){
            return false;
        }
    }
}
