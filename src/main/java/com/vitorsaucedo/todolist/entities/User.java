package com.vitorsaucedo.todolist.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Entidade que representa os usuários do sistema.
 * <p>
 * Implementa {@link UserDetails} para servir como o objeto principal de autenticação
 * do Spring Security. Isso unifica o modelo de domínio (banco de dados) com o modelo
 * de segurança, evitando a necessidade de classes separadas para login e dados do usuário.
 *
 * @author Vitor Saucedo
 */
@Entity
@Table(name = "tb_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * O login único do usuário (email ou username).
     * Usado como chave de busca durante a autenticação.
     */
    @Column(unique = true, nullable = false)
    private String login;

    /**
     * Hash da senha (BCrypt).
     * <p>
     */
    @Column(nullable = false)
    private String password;

    /**
     * Retorna as autorizações (Roles/Permissões) do usuário.
     * <p>
     * <b>Decisão de Projeto:</b> Retornando uma lista vazia (`List.of()`) pois, neste momento,
     * não estamos implementando controle de acesso baseado em roles (RBAC).
     * Todos os usuários autenticados têm o mesmo nível de acesso básico.
     * <p>
     * Futuro: Retornar algo como `List.of(new SimpleGrantedAuthority("ROLE_USER"))`.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    /**
     * Mapeia o campo 'login' da nossa entidade para o conceito de 'username' do Spring Security.
     */
    @Override
    public String getUsername() { return login; }

    /*
     * As configurações abaixo (AccountNonExpired, AccountNonLocked, etc.)
     * retornam 'true' hardcoded.
     * * Motivo: Em aplicações simples (MVP), não costumamos gerenciar validade de conta,
     * bloqueio temporário ou expiração de credenciais via banco de dados.
     * Se um dia precisarmos (ex: "bloquear usuário após 3 tentativas"),
     * criaremos campos booleanos no banco para controlar isso dinamicamente.
     */

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}