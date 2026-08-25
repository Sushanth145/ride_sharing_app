package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.exception.ApiException;
import com.example.demo.model.Account;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class DefaultAuthService implements AuthService {
    private final ConcurrentHashMap<String, Account> accounts;
    private final FileStateStore store;
    private final TokenService tokens;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    public DefaultAuthService(FileStateStore store, TokenService tokens) { this.store=store; this.accounts=store.accounts(); this.tokens=tokens; }
    public AuthResponse register(RegisterRequest request) {
        required(request.name(), "name"); required(request.email(), "email"); required(request.password(), "password");
        if(request.role()==null) throw new IllegalArgumentException("role is required");
        if(accounts.values().stream().anyMatch(a -> a.email().equalsIgnoreCase(request.email()))) throw new ApiException(HttpStatus.CONFLICT, "An account already exists for this email");
        Account account=new Account(UUID.randomUUID().toString(),request.name(),request.email(),passwords.encode(request.password()),request.role(),Instant.now()); accounts.put(account.id(),account);store.save();return reply(account);
    }
    public AuthResponse login(LoginRequest request) {
        Account account=accounts.values().stream().filter(a -> a.email().equalsIgnoreCase(request.email())).findFirst().orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
        if(!passwords.matches(request.password(),account.passwordHash()))throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password");return reply(account);
    }
    private AuthResponse reply(Account account){return new AuthResponse(tokens.issue(account),account.id(),account.name(),account.role());}
    private void required(String value,String field){if(value==null||value.isBlank())throw new IllegalArgumentException(field+" is required");}
}
