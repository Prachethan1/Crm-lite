package com.crm_backend.crm.auth;

import com.crm_backend.crm.security.JwtService;
import com.crm_backend.crm.user.User;
import com.crm_backend.crm.user.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users; private final BCryptPasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository u, BCryptPasswordEncoder e, JwtService j){ users=u; encoder=e; jwt=j;}

    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req){
        if(users.existsByEmail(req.email())) throw new IllegalArgumentException("Email already registered");
        User u = new User();
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        u = users.save(u);
        String token = jwt.createToken(u.getId().toString(), u.getEmail());
        return new AuthDtos.AuthResponse(u.getId(), u.getEmail(), token);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req){
        User u = users.findByEmail(req.email()).orElseThrow(()-> new IllegalArgumentException("Invalid credentials"));
        if(!encoder.matches(req.password(), u.getPasswordHash())) throw new IllegalArgumentException("Invalid credentials");
        String token = jwt.createToken(u.getId().toString(), u.getEmail());
        return new AuthDtos.AuthResponse(u.getId(), u.getEmail(), token);
    }
}

