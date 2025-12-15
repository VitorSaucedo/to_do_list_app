package com.vitorsaucedo.todolist.services;

import com.vitorsaucedo.todolist.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service responsável pela integração com o Spring Security para autenticação.
 * <p>
 * Esta classe implementa a interface padrão {@link UserDetailsService}, permitindo
 * que o Spring Security consulte nosso banco de dados para validar credenciais
 * durante o processo de login.
 *
 * @author Vitor Saucedo
 */
@Service
@RequiredArgsConstructor // Injeção de dependência via construtor
public class AuthorizationService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Método callback invocado automaticamente pelo Spring Security quando um usuário tenta logar.
     * * @param username O login (email ou nome de usuário) enviado na requisição.
     * @return Um objeto {@link UserDetails} contendo as credenciais e permissões do usuário.
     * @throws UsernameNotFoundException Se o usuário não for encontrado no banco de dados.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Busca o usuário no repositório
        UserDetails user = userRepository.findByLogin(username);

        // GUARDA DE SEGURANÇA (Best Practice):
        // O contrato do Spring Security EXIGE que lancemos uma exceção se o usuário não existir.
        // Retornar 'null' aqui pode causar um NullPointerException genérico dentro do filtro de
        // autenticação do Spring, dificultando o debug e o tratamento de erro (403 vs 500).
        if (user == null) {
            throw new UsernameNotFoundException("Usuário não encontrado com o login: " + username);
        }

        return user;
    }
}