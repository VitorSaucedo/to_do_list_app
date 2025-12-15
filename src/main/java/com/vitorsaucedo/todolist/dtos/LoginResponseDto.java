package com.vitorsaucedo.todolist.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objeto de resposta contendo o Token JWT gerado após login")
public record LoginResponseDto(

        @Schema(description = "Token de acesso (Bearer)", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ2aXRvciIsImV4cCI6MTcw...")
        String token
) {}