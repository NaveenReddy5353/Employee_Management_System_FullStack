package com.example.Employee_Management.Util;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtUtil {

	//private static final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
	private static final String SECRET =
		    "my-super-secret-key-which-is-at-least-32-characters-long";
		private static final Key SECRET_KEY =
		    Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

	public static final long EXPIRATION_TIME = 1000 * 60 * 10; 
	public static final long REFRESH_EXPIRATION = 1000 * 60 * 15;

	public String generateToken(String username, String role) {
		return Jwts.builder().setSubject(username).claim("role", role).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
				.claim("role", role)
				.signWith(SECRET_KEY).compact();
	}
	
 
	public String generateRefreshToken(String username,String role) {
	    return Jwts.builder()
	            .setSubject(username)
	            .claim("role",role)
	            .setIssuedAt(new Date())
	            .setExpiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION))
	            .signWith(SECRET_KEY)
	            .compact();
	}


	public String extractUsername(String token) {
		return getClaims(token).getSubject();
	}
	
	 public String extractRole(String token) {
	        return getClaims(token).get("role", String.class); 
	    }

	public Claims getClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(SECRET_KEY).build().parseClaimsJws(token).getBody();
	}
	
	public boolean isTokenValid(String token) {
	    try {
	        Claims claims = getClaims(token);
	        log.debug("Token valid for user={}", claims.getSubject());
	        return true;
	    } catch (ExpiredJwtException e) {
	        log.warn("JWT token expired", e);
	    } catch (SignatureException e) {
	        log.error("Invalid JWT signature", e);
	    } catch (Exception e) {
	        log.error("Invalid JWT token", e);
	    }
	    return false;
	}


}
