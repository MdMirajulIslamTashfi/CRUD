package com.example.CRUD.server;

import com.example.CRUD.exceptionHandler.JwtServerException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtServerClient {
    private final RestTemplate restTemplate;

    public final String generateJwtUrl="http://localhost:8081/api/jwt/generate";
    public final String validateJwtUrl="http://localhost:8081/api/jwt/validate";

    public record TokenResult(String token, long expiresInMs){}

    public TokenResult generateToken(String email, String password, String role){
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> map = Map.of("email", email, "password", password, "role", role);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(map, headers);

        try{
            ResponseEntity<Map> response = restTemplate.postForEntity(generateJwtUrl, request, Map.class);
            if(response.getStatusCode() == HttpStatus.OK & response.getBody() != null){
                Object token = response.getBody().get("token");
                long expiresInMs = getLong(response.getBody(), "expiresInMs");
                if(token != null){ return new TokenResult(token.toString(), expiresInMs); }
                throw new JwtServerException("jwt-server response missing 'token' field");
            }
            throw new JwtServerException("jwt-server returned status: " + response.getStatusCode());
        } catch (ResourceAccessException ex) {
            throw new JwtServerException("jwt-server is not reachable. Make sure it is running.");
        } catch (JwtServerException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new JwtServerException("Token generation failed: " + ex.getMessage());
        }

    }

    public record ValidateResult(boolean valid, String message, String email, String role) {}

    public ValidateResult validateToken(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of("token", token);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    validateJwtUrl, toEntity(body), Map.class);

            Map<?, ?> resp = response.getBody();
            boolean valid = Boolean.TRUE.equals(resp.get("valid"));
            String email = resp.get("email") != null ? resp.get("email").toString() : null;
            String role = resp.get("role") != null ? resp.get("role").toString() : null;
            String message = resp.get("message") != null ? resp.get("message").toString() : null;

            return new ValidateResult(valid, message, email, role);

        } catch (ResourceAccessException ex) {
            throw new JwtServerException("jwt-server is not reachable. Make sure it is running on port 9090.");
        } catch (JwtServerException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new JwtServerException(ex.getMessage());
        }
    }

    // Helper method
    private HttpEntity<Object> toEntity(Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(body, headers);
    }

    private long getLong(Map<?, ?> map, String key) {
        Object val = map.get(key);
        if (val == null) return 0L;
        return ((Number) val).longValue();
    }

}
