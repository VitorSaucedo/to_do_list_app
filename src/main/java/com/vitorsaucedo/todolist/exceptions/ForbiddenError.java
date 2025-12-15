package com.vitorsaucedo.todolist.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "Acesso Negado (403 Forbidden)")
public class ForbiddenError extends StandardError {

    @Override
    @Schema(description = "Código de status HTTP", example = "403")
    public Integer getStatus() {
        return super.getStatus();
    }

    @Override
    @Schema(description = "Descrição do erro", example = "Forbidden")
    public String getError() {
        return super.getError();
    }

    @Override
    @Schema(description = "Mensagem", example = "Acesso negado")
    public String getMessage() {
        return super.getMessage();
    }
}