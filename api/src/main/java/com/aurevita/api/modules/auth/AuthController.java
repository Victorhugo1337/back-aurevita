package com.aurevita.api.modules.auth;

import com.aurevita.api.common.dto.ApiResponse;
import com.aurevita.api.modules.auth.dto.LoginRequest;
import com.aurevita.api.modules.auth.dto.LoginResponse;
import com.aurevita.api.modules.user.entity.User;
import com.aurevita.api.modules.user.repository.UserRepository;
import com.aurevita.api.security.jwt.JwtProperties;
import com.aurevita.api.security.jwt.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Autenticação JWT")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final UserRepository userRepository;

    @PostMapping("/login")
    @Operation(summary = "Login — retorna JWT")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getId(), user.getType());

        LoginResponse response = LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getType())
                .expiresIn(jwtProperties.getExpirationMinutes() * 60L)
                .build();

        return ResponseEntity.ok(ApiResponse.ok(response, "Login realizado com sucesso"));
    }
}
