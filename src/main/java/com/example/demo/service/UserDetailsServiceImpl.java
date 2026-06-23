package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação de {@link UserDetailsService} para o Spring Security.
 *
 * <p>O Spring Security chama {@code loadUserByUsername} durante a autenticação
 * via {@code AuthenticationManager}. Neste projeto, o "username" é o e-mail
 * do usuário — esse contrato é estabelecido em {@link SecurityConfig}.</p>
 *
 * <p>{@code @Transactional} é necessário porque o campo {@code company} de
 * {@link User} é LAZY — sem a transação aberta, acessar {@code user.getCompany()}
 * no {@link JwtService} causaria {@code LazyInitializationException}.</p>
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailAndActiveTrue(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado para o e-mail: " + email));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                user.isActive(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority(user.getRole().name()))
        );
    }
}
