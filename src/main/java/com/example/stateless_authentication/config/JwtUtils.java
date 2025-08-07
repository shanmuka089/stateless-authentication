package com.example.stateless_authentication.config;

import com.example.stateless_authentication.entities.UserToken;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JwtUtils
{
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    public String encodeToken(UserToken userToken)
    {
        String token = Jwts.builder().subject(userToken.getUsername())
                .claim("email", userToken.getEmail())
                .claim("roles", userToken.getRoles())
                .claim("creation", userToken.getCreation())
                .claim("expiration", userToken.getExpiration())
                .claim("isEnabled", userToken.isEnabled())
                .signWith(io.jsonwebtoken.SignatureAlgorithm.HS256, jwtSecret)
                .compact();
        return token;
    }
    
    public UserToken decodeToken(String token)
    {
        var claims = Jwts.parser()
                .setSigningKey(jwtSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        UserToken userToken = new UserToken();
        
        userToken.setUsername(claims.getSubject());
        userToken.setEmail(claims.get("email", String.class));
        userToken.setRoles(claims.get("roles", List.class));
        userToken.setCreation(claims.get("creation", Long.class));
        userToken.setExpiration(claims.get("expiration", Long.class));
        userToken.setEnabled(claims.get("isEnabled", Boolean.class));
        
        
        return userToken;
    }
    
    public boolean isValidToken(String token) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
