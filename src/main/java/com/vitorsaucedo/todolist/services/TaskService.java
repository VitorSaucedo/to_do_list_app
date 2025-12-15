package com.vitorsaucedo.todolist.services;

import com.vitorsaucedo.todolist.dtos.TaskDto;
import com.vitorsaucedo.todolist.entities.Task;
import com.vitorsaucedo.todolist.entities.User;
import com.vitorsaucedo.todolist.exceptions.ResourceNotFoundException;
import com.vitorsaucedo.todolist.repositories.TaskRepository;
import com.vitorsaucedo.todolist.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsável por encapsular a lógica de negócios relacionada às Tarefas (Tasks).
 * * <p>Esta classe gerencia o ciclo de vida das tarefas, incluindo criação, atualização,
 * listagem e exclusão. Todas as operações de escrita são transacionais para garantir
 * a integridade dos dados. Além disso, a classe implementa verificações de segurança
 * em nível de serviço para garantir que usuários manipulem apenas seus próprios dados.
 *
 * @author Vitor Saucedo
 */
@Service
@RequiredArgsConstructor // Injeção de dependência via construtor (Best Practice do Lombok)
@Transactional // Garante atomicidade: ou tudo é executado no banco, ou nada é (rollback em caso de erro)
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    /**
     * Recupera o usuário atualmente autenticado no contexto de segurança do Spring.
     * * <p>Este método helper abstrai a complexidade de obter o Principal, lidando com
     * casos onde o Principal já é a entidade User ou apenas o username (String).
     * Isso centraliza a lógica de autenticação dentro do Service layer.
     *
     * @return A entidade {@link User} autenticada.
     */
    private User getAuthenticatedUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof User) {
            return (User) principal;
        }

        // Fallback: busca no banco caso o contexto tenha apenas o username (comum em JWT filters simples)
        String username = (String) principal;
        return (User) userRepository.findByLogin(username);
    }

    /**
     * Lista todas as tarefas pertencentes ao usuário logado.
     * O retorno é convertido para DTO para não expor a entidade JPA diretamente.
     */
    public List<TaskDto> listAll() {
        User user = getAuthenticatedUser();
        // Utiliza stream para mapeamento limpo de Entidade -> DTO
        return taskRepository.findAllByUserOrderByCreationDateDesc(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Lista tarefas pendentes.
     * Nota: A implementação do repositório deve garantir a filtragem pelo usuário logado
     * para evitar vazamento de dados entre usuários.
     */
    public List<TaskDto> listPending() {
        User user = getAuthenticatedUser();

        return taskRepository.findPendingTasks(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Lista tarefas finalizadas.
     */
    public List<TaskDto> listFinished() {
        User user = getAuthenticatedUser();

        return taskRepository.findFinishedTasks(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Busca uma tarefa por ID.
     * @throws ResourceNotFoundException se o ID não existir.
     */
    public TaskDto getById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return toDto(task);
    }

    /**
     * Cria uma nova tarefa e a associa automaticamente ao usuário autenticado.
     * * @param taskDto Dados de entrada da tarefa.
     * @return O DTO da tarefa persistida.
     */
    public TaskDto create(TaskDto taskDto) {
        User user = getAuthenticatedUser();

        Task task = new Task();
        task.setUser(user); // Vínculo mandatório de segurança
        task.setName(taskDto.name());
        task.setDescription(taskDto.description());

        // Tratamento para garantir que booleanos nulos virem false
        task.setFinished(Boolean.TRUE.equals(taskDto.isFinished()));

        if(taskDto.creationDate() != null) {
            task.setCreationDate(taskDto.creationDate());
        }

        Task savedTask = taskRepository.save(task);
        return toDto(savedTask);
    }

    /**
     * Atualiza os dados de uma tarefa existente.
     * Inclui validação de propriedade (IDOR protection) para impedir que um usuário edite
     * a tarefa de outro.
     */
    public TaskDto update(Long id, TaskDto taskDto) {
        User user = getAuthenticatedUser();

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        // Security Check: O usuário logado é dono desta tarefa?
        validateTaskOwnership(task, user);

        task.setName(taskDto.name());
        task.setDescription(taskDto.description());
        task.setCreationDate(taskDto.creationDate());

        Task updatedTask = taskRepository.save(task);
        return toDto(updatedTask);
    }

    /**
     * Altera apenas o status de finalização da tarefa (toggle).
     */
    public TaskDto changeStatus(Long id) {
        User user = getAuthenticatedUser();
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskOwnership(task, user);

        task.setFinished(!task.isFinished()); // Inverte o estado atual
        Task updatedTask = taskRepository.save(task);
        return toDto(updatedTask);
    }

    /**
     * Remove uma tarefa do banco de dados.
     */
    public void delete(Long id) {
        User user = getAuthenticatedUser();

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        validateTaskOwnership(task, user);

        taskRepository.delete(task);
    }

    /**
     * Método auxiliar para validar se a tarefa pertence ao usuário.
     * Extraído para evitar duplicação de código nos métodos de update e delete.
     */
    private void validateTaskOwnership(Task task, User user) {
        if (!task.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access Denied"); // Idealmente, usar AccessDeniedException do Spring Security
        }
    }

    /**
     * Mapper manual de Entidade para DTO.
     * Mantido dentro da classe por simplicidade, mas em projetos maiores poderia ser
     * extraído para uma classe 'TaskMapper' ou usar MapStruct.
     */
    private TaskDto toDto(Task task) {
        return new TaskDto(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.isFinished(),
                task.getCreationDate()
        );
    }
}