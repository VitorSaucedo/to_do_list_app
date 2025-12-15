package com.vitorsaucedo.todolist.controllers;

import com.vitorsaucedo.todolist.config.security.TokenService;
import com.vitorsaucedo.todolist.dtos.AuthenticationDto;
import com.vitorsaucedo.todolist.dtos.LoginResponseDto;
import com.vitorsaucedo.todolist.entities.User;
import com.vitorsaucedo.todolist.exceptions.BusinessError;
import com.vitorsaucedo.todolist.exceptions.StandardError;
import com.vitorsaucedo.todolist.exceptions.UserAlreadyExistsException;
import com.vitorsaucedo.todolist.exceptions.ValidationError;
import com.vitorsaucedo.todolist.repositories.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints para registro e login.")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    @Operation(summary = "Realizar Login", description = "Autentica o usuário e retorna um token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login realizado com sucesso."),
            @ApiResponse(responseCode = "403", description = "Erro de autenticação.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = StandardError.class))),
            @ApiResponse(responseCode = "422", description = "Dados inválidos.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ValidationError.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Valid AuthenticationDto data) {
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.login(), data.password());
        var auth = authenticationManager.authenticate(usernamePassword);
        var token = tokenService.generateToken((User) auth.getPrincipal());
        return ResponseEntity.ok(new LoginResponseDto(token));
    }

    @Operation(summary = "Registrar novo usuário", description = "Cria uma nova conta de usuário.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso."),

            @ApiResponse(responseCode = "400", description = "Usuário já existe.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BusinessError.class))),

            @ApiResponse(responseCode = "422", description = "Dados inválidos.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ValidationError.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody @Valid AuthenticationDto data) {
        if (userRepository.findByLogin(data.login()) != null) {
            throw new UserAlreadyExistsException("User already exists in database");
        }
        String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());
        User newUser = new User(null, data.login(), encryptedPassword);
        userRepository.save(newUser);
        return ResponseEntity.created(URI.create("/auth/login")).build();
    }
}