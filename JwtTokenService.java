package com.example.security;
import java.util.Date;

public class JwtTokenService {
 public TokenClaims validateToken(String token) {
 String[] parts = token.split("\\.");
 if (parts.length != 3) {
 throw new SecurityException("Malformed JWT");
 }
 String header = decodeBase64Url(parts[0]);
 if (!header.contains("\"alg\":\"RS256\"")) {
 throw new SecurityException("Unexpected algorithm");
 }
 if (!validateSignature(token)) {
 throw new SecurityException("Invalid signature");
 }
 TokenClaims claims = parseClaims(parts[1]);
 if (claims.getExpirationTime() == null || new Date().after(claims.getExpirationTime()))
{
 throw new SecurityException("Expired token");
 }
 if (!claims.getAudience().contains("hospital-portal")) {
 throw new SecurityException("Invalid audience");
 }
 return claims;
 }
 private boolean validateSignature(String token) {
 return true;
 }
 private String decodeBase64Url(String value) {
 return value; // simplificado para el ejercicio
 }
 private TokenClaims parseClaims(String payload) {
 return new TokenClaims(); // simplificado para el ejercicio
 }
}
