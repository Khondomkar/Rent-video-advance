package com.rentvideo.controller;

import com.rentvideo.config.JwtService;
import com.rentvideo.dto.AuthResponse;
import com.rentvideo.dto.LoginRequest;
import com.rentvideo.dto.RegisterRequest;
import com.rentvideo.model.Role;
import com.rentvideo.model.User;
import com.rentvideo.service.CustomUserDetailsService;
import com.rentvideo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(request.getRole() != null ? request.getRole() : Role.CUSTOMER);
        
        User registeredUser = userService.registerUser(user);
        
        UserDetails userDetails = userDetailsService.loadUserByUsername(registeredUser.getEmail());
        String jwtToken = jwtService.generateToken(userDetails);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(jwtToken, "User registered successfully"));
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwtToken = jwtService.generateToken(userDetails);
        
        return ResponseEntity.ok(new AuthResponse(jwtToken, "Login successful"));
    }
    
    @GetMapping("/test")
    public String test() {
        return "Auth endpoint working!";
    }
}