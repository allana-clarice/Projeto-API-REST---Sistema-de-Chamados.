package br.edu.ifrn.chamados.security;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public AuthenticationManager authenticationManager(UsuarioDetailsService usuarios, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(usuarios);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwt,
                                                  UsuarioDetailsService usuarios, SecurityErrors erros) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> erros.responder(req, res, 401, "Autenticação necessária"))
                .accessDeniedHandler((req, res, ex) -> erros.responder(req, res, 403, "Acesso negado")))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/auth/registrar", "/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/usuarios/*/chamados").authenticated()
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                // A leitura dos cadastros permite ao solicitante escolher a categoria.
                .requestMatchers(HttpMethod.GET, "/setores/**", "/categorias/**").authenticated()
                .requestMatchers("/setores/**", "/categorias/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/chamados").hasRole("SOLICITANTE")
                .requestMatchers(HttpMethod.PATCH, "/chamados/*/cancelar").hasRole("SOLICITANTE")
                .requestMatchers(HttpMethod.PATCH, "/chamados/*/assumir", "/chamados/*/resolver").hasRole("TECNICO")
                .requestMatchers(HttpMethod.POST, "/chamados/*/interacoes").hasAnyRole("SOLICITANTE", "TECNICO")
                .anyRequest().authenticated())
            .addFilterBefore(new JwtFilter(jwt, usuarios, erros), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
