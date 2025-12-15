package com.vitorsaucedo.todolist.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor
@Schema(description = "Estrutura de erro específica para falhas de validação (422 Unprocessable Entity)")
public class ValidationError extends StandardError {

    @Schema(description = "Lista de campos que falharam na validação")
    private final List<FieldMessage> errors = new ArrayList<>();

    @Override
    @Schema(description = "Código de status HTTP", example = "422")
    public Integer getStatus() {
        return super.getStatus();
    }

    @Override
    @Schema(description = "Descrição curta do erro", example = "Validation Exception")
    public String getError() {
        return super.getError();
    }

    public void addError(String fieldName, String message) {
        errors.add(new FieldMessage(fieldName, message));
    }
}