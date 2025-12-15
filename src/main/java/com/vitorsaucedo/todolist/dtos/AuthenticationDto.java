package com.vitorsaucedo.todolist.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados necessários para autenticação e registro")
public record AuthenticationDto(

        @Schema(description = "Login do usuário", example = "vitor.saucedo")
        String login,

        @Schema(description = "Senha do usuário", example = "senhaSecreta123")
        String password
) {}