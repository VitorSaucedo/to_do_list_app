package com.vitorsaucedo.todolist.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Detalhe de erro de validação em um campo específico")
public class FieldMessage {

    @Schema(description = "Nome do campo que falhou", example = "name")
    private String fieldName;

    @Schema(description = "Mensagem de erro da validação", example = "task name cannot be empty")
    private String message;
}