package com.jio.dms.pricing.platform.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Component
public class JwtService {

  @Value("${onboarding.jwt.secret}")
  private String secretKey;

  private SecretKey key() {
    byte[] decodedKey = secretKey.getBytes();

    return new SecretKeySpec(decodedKey, 0, decodedKey.length, SignatureAlgorithm.HS256.getValue());
  }

  public Claims parseToken(String token) {

    Jws<Claims> claimsJws = Jwts.parser()
      .setSigningKey(key())
      .parseClaimsJws(token);

    return claimsJws.getBody();
  }

  public boolean validateToken(String token) {
    try {
      Jwts.parser().setSigningKey(key()).parseClaimsJws(token);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  public String extractUsername(String token) {
    try {
      Claims claims = parseToken(token);
      return claims.getSubject();
    } catch (Exception e) {
      return null;
    }
  }

  public String extractDomainId(String token) {
    try {
      Claims claims = parseToken(token);
      Object domainId = claims.get("domainId");
      if (domainId == null) {
        return "swetha.admin";
      } else {
        return domainId.toString();
      }
    } catch (Exception e) {
      return null;
    }
  }
}
