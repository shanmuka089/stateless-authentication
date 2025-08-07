package com.example.stateless_authentication.config;

import com.example.stateless_authentication.entities.UserToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AuthenticationFilter is a custom filter that checks for the presence of a JWT in the Authorization header of incoming requests.
 * It is designed to be used in a Spring Boot application to secure endpoints that require authentication.
 * This filter will intercept requests and validate the JWT token, allowing access to protected resources only if the token is valid.
 * It skips filtering for certain paths such as "/register", "/login", and "/error" to allow unauthenticated access to those endpoints.
 * This filter is part of a stateless authentication mechanism, where the server does not maintain any session state for the user.
 * It relies on the JWT token provided in the request to authenticate the user and authorize access to resources.
 * This filter is typically registered in the security configuration of the application to ensure that it processes requests before they reach the controllers.
 * It is important to ensure that the JWT token is properly signed and verified to prevent unauthorized access to protected resources.
 * We can annotate with @Component to make it a Spring bean, allowing it to be automatically detected and registered in the application context.
 * 
 */
@Component
public class AuthenticationFilter extends OncePerRequestFilter
{
    @Autowired
    private JwtUtils jwtUtils;
    
    Set<String> allowedPaths = Set.of("/register", "/signIn", "/error");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {
        String authorization = request.getHeader("Authorization");
        if(authorization == null || !authorization.startsWith("Bearer "))
        {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Missing or invalid Authorization header");
            return;
        }
        
        String jwtToken = authorization.substring(7);
        
        UserToken userToken = jwtUtils.decodeToken(jwtToken);
        
        if(userToken.getCreation() > userToken.getExpiration()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Token has expired");
            return;
        }

        List<GrantedAuthority> authorities = userToken.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userToken.getUsername(),
                null,
                authorities
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        doFilter(request, response, filterChain);
    }
    
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request)
    {
        return allowedPaths.contains(request.getRequestURI());
    }

}
