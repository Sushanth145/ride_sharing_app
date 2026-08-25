package com.example.demo.service;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.example.demo.model.Account;

@Component
public class TokenService {
    private final byte[] secret;
    public TokenService(@Value("${rideshare.auth.secret}") String secret) { this.secret = secret.getBytes(StandardCharsets.UTF_8); }
    public String issue(Account account) { String payload=account.id()+":"+account.role()+":"+(Instant.now().plusSeconds(86400).getEpochSecond()); return Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes(StandardCharsets.UTF_8))+"."+signature(payload); }
    public boolean valid(String token) { try { String[] p=token.split("\\."); if(p.length!=2)return false;String payload=new String(Base64.getUrlDecoder().decode(p[0]),StandardCharsets.UTF_8);return signature(payload).equals(p[1])&&Long.parseLong(payload.split(":")[2])>Instant.now().getEpochSecond(); } catch(Exception e){return false;} }
    private String signature(String payload) { try { Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret,"HmacSHA256"));return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8))); } catch(Exception e){throw new IllegalStateException("Token signing failed",e);} }
}
