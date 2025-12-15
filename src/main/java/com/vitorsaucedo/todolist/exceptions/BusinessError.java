package com.vitorsaucedo.todolist.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "Erro de Regra de Negócio (400 Bad Request)")
public class BusinessError extends StandardError {

    @Override
    @Schema(description = "Código de status HTTP", example = "400")
    public Integer getStatus() {
        return super.getStatus();
    }

    @Override
    @Schema(description = "Descrição curta do erro", example = "Business Exception")
    public String getError() {
        return super.getError();
    }

    @Override
    @Schema(description = "Mensagem", example = "Usuário já existe na base de dados")
    public String getMessage() {
        return super.getMessage();
    }
}