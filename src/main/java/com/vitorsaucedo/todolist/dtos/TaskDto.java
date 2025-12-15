package com.vitorsaucedo.todolist.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Objeto de transferência de dados para Tarefas")
public record TaskDto(

        @Schema(description = "ID único da tarefa (gerado automaticamente)", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Nome/Título da tarefa", example = "Estudar Spring Boot", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "task name cannot be empty")
        @Size(max = 255, message = "task name can't have more than 255 characters")
        String name,

        @Schema(description = "Descrição detalhada da tarefa", example = "Revisar anotações sobre DTOs e Controllers")
        @Size(max = 1000, message = "task description cannot be above 1000 characters")
        String description,

        @Schema(description = "Status de conclusão", example = "false", defaultValue = "false")
        Boolean isFinished,

        @Schema(description = "Data e hora de criação", example = "2023-12-25T14:30:00", accessMode = Schema.AccessMode.READ_ONLY)
        LocalDateTime creationDate
) {
}