package com.vitorsaucedo.todolist.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Estrutura padrão para retorno de erros da API")
public class StandardError {

    @Schema(description = "Momento exato do erro", example = "2023-12-25T18:00:00")
    private LocalDateTime timestamp;

    @Schema(description = "Código de status HTTP", example = "400")
    private Integer status;

    @Schema(description = "Descrição curta do erro", example = "Error message")
    private String error;

    @Schema(description = "Mensagem detalhada", example = "Detailed error cause")
    private String message;

    @Schema(description = "URI requisitada", example = "/api/path")
    private String path;
}