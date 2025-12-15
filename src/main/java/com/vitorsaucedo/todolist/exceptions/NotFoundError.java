package com.vitorsaucedo.todolist.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "Recurso não encontrado (404 Not Found)")
public class NotFoundError extends StandardError {

    @Override
    @Schema(example = "404")
    public Integer getStatus() { return super.getStatus(); }

    @Override
    @Schema(example = "Resource Not Found")
    public String getError() { return super.getError(); }
}