package com.vitorsaucedo.todolist.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entidade que representa uma unidade de trabalho (Tarefa) no sistema.
 * <p>
 * Contém os dados descritivos da tarefa e mantém o relacionamento com o {@link User}
 * proprietário. Esta classe utiliza anotações do Lombok para reduzir boilerplate
 * e do Hibernate para gestão automática de metadados (timestamp).
 *
 * @author Vitor Saucedo
 */
@Entity
@Table(name= "tb_tasks")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 1000)
    private String description;

    /**
     * Flag de estado da tarefa.
     * Inicializada como 'false' por padrão para garantir consistência em novas instâncias.
     * Mapeada como boolean primitivo para evitar NullPointerException, garantindo
     * que no banco seja sempre 0 ou 1 (bit).
     */
    @Column(nullable = false)
    private boolean isFinished = false;

    /**
     * Data de criação do registro (Auditoria).
     * <p>
     * A anotação @CreationTimestamp instrui o Hibernate a preencher este campo
     * automaticamente na primeira persistência.
     * 'updatable = false' garante a integridade histórica: a data de criação
     * nunca muda, mesmo que a tarefa seja editada.
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime creationDate;

    /**
     * Relacionamento Muitos-para-Um com Usuário.
     * <p>
     * <b>Mecanismos de Proteção:</b>
     * <ul>
     * <li>@JsonIgnore: Impede que o objeto User seja serializado dentro da Task ao retornar JSON
     * para o front-end. Isso evita vazamento de dados sensíveis (senha do user) e
     * loops infinitos de serialização (Task -> User -> Task...).</li>
     * <li>@ToString.Exclude: Impede que o Lombok gere um toString chamando o toString do User,
     * o que causaria StackOverflowError em logs.</li>
     * </ul>
     */
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    @ToString.Exclude
    private User user;

    /*
     * FIXME: Construtor Legado/Gerado Automaticamente
     * Este construtor parece ter sido gerado por uma IDE ou refatoração incorreta.
     * Ele aceita um Object genérico e não realiza nenhuma atribuição.
     *
     * AÇÃO RECOMENDADA: Remover este construtor, pois o @AllArgsConstructor do Lombok
     * já cobre a necessidade de construtor cheio, e este aqui não está funcional.
     */
    public Task(Object o, String s, String desc, boolean b, LocalDateTime now) {
        // Todo: Remover ou implementar corretamente
    }
}