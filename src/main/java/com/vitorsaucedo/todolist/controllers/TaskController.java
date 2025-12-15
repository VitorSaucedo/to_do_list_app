package com.vitorsaucedo.todolist.controllers;

import com.vitorsaucedo.todolist.dtos.TaskDto;
import com.vitorsaucedo.todolist.exceptions.ForbiddenError;
import com.vitorsaucedo.todolist.exceptions.NotFoundError;
import com.vitorsaucedo.todolist.exceptions.ValidationError;
import com.vitorsaucedo.todolist.services.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tarefas", description = "Endpoints para gerenciamento de tarefas.")
public class TaskController {

    private final TaskService taskService;

    @Operation(summary = "Listar todas as tarefas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class)))
    })
    @GetMapping
    public ResponseEntity<List<TaskDto>> listAll() {
        return ResponseEntity.ok(taskService.listAll());
    }

    @Operation(summary = "Listar tarefas pendentes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class)))
    })
    @GetMapping("/pending")
    public ResponseEntity<List<TaskDto>> listPending() {
        return ResponseEntity.ok(taskService.listPending());
    }

    @Operation(summary = "Listar tarefas concluídas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class)))
    })
    @GetMapping("/finished")
    public ResponseEntity<List<TaskDto>> listFinished() {
        return ResponseEntity.ok(taskService.listFinished());
    }

    @Operation(summary = "Buscar tarefa por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Encontrada"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class))),
            @ApiResponse(responseCode = "404", description = "Não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = NotFoundError.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @Operation(summary = "Criar nova tarefa")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Criada"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class))),
            @ApiResponse(responseCode = "422", description = "Dados inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ValidationError.class)))
    })
    @PostMapping
    public ResponseEntity<TaskDto> create(@Valid @RequestBody TaskDto taskDto) {
        TaskDto newTask = taskService.create(taskDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(newTask);
    }

    @Operation(summary = "Atualizar tarefa")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Atualizada"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class))),
            @ApiResponse(responseCode = "404", description = "Não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = NotFoundError.class))),
            @ApiResponse(responseCode = "422", description = "Dados inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ValidationError.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> update(@PathVariable Long id, @Valid @RequestBody TaskDto taskDto) {
        return ResponseEntity.ok(taskService.update(id, taskDto));
    }

    @Operation(summary = "Alternar status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class))),
            @ApiResponse(responseCode = "404", description = "Não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = NotFoundError.class)))
    })
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<TaskDto> changeStatus(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.changeStatus(id));
    }

    @Operation(summary = "Deletar tarefa")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Deletada"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ForbiddenError.class))),
            @ApiResponse(responseCode = "404", description = "Não encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = NotFoundError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}