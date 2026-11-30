
package br.com.uninter.lanchonete;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import jakarta.servlet.DispatcherType;

import tools.jackson.databind.json.JsonMapper;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    @ConditionalOnProperty(
        name = "spring.h2.console.enabled",
        havingValue = "true"
    )
    public SecurityFilterChain h2ConsoleSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http.securityMatcher(PathRequest.toH2Console());

        http.authorizeHttpRequests(auth -> auth
            .anyRequest().permitAll()
        );

        http.csrf(csrf -> csrf.disable());

        http.headers(headers -> headers
            .frameOptions(frame -> frame.sameOrigin())
        );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JsonMapper jsonMapper) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

      
        AuthenticationEntryPoint erroAutenticacao =
                (request, response, exception) -> {

            new BearerTokenAuthenticationEntryPoint()
                    .commence(request, response, exception);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                jsonMapper.writeValueAsString(Map.of(
                    "status", response.getStatus(),
                    "mensagem", "Token ausente, invalido ou expirado",
                    "path", request.getRequestURI()
                ))
            );
        };

        AccessDeniedHandler erroPermissao =
                (request, response, exception) -> {

            new BearerTokenAccessDeniedHandler()
                    .handle(request, response, exception);

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                jsonMapper.writeValueAsString(Map.of(
                    "status", response.getStatus(),
                    "mensagem", "Acesso negado. Permissao insuficiente",
                    "path", request.getRequestURI()
                ))
            );
        };

        http.exceptionHandling(exception -> exception
            .authenticationEntryPoint(erroAutenticacao)
            .accessDeniedHandler(erroPermissao)
        );

        http.authorizeHttpRequests(auth -> auth

            .dispatcherTypeMatchers(DispatcherType.ERROR)
            .permitAll()

            .requestMatchers(
                "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs",
                "/v3/api-docs/**"
            )
            .permitAll()

            
            .requestMatchers(HttpMethod.POST, "/usuarios")
            .permitAll()

            .requestMatchers(HttpMethod.POST, "/login")
            .permitAll()

          
            .requestMatchers(
                HttpMethod.GET, "/produtos", "/produtos/**")
            .hasAnyRole("CLIENTE", "ATENDENTE", "GERENTE", "ADMIN")

          
            .requestMatchers(HttpMethod.POST, "/produtos")
            .hasAnyRole("GERENTE", "ADMIN")

            
            .requestMatchers(HttpMethod.PUT, "/produtos/**")
            .hasAnyRole("GERENTE", "ADMIN")

            .requestMatchers(HttpMethod.DELETE, "/produtos/**")
            .hasRole("ADMIN")

           
            .requestMatchers(HttpMethod.DELETE, "/clientes/**")
            .hasRole("ADMIN")

           
            .requestMatchers("/clientes", "/clientes/**")
            .hasAnyRole("ATENDENTE", "GERENTE", "ADMIN")

          
            .requestMatchers(HttpMethod.DELETE, "/pedidos/*")
            .hasRole("ADMIN")

            
            .requestMatchers(HttpMethod.PUT, "/pedidos/*/status")
            .hasAnyRole("ATENDENTE", "GERENTE", "ADMIN")

            
            .requestMatchers(HttpMethod.PUT, "/pedidos/*/pagamento")
            .hasAnyRole("GERENTE", "ADMIN")


            .requestMatchers(
                HttpMethod.GET, "/pedidos", "/pedidos/*")
            .hasAnyRole("CLIENTE", "ATENDENTE", "GERENTE", "ADMIN")

           
            .requestMatchers(HttpMethod.POST, "/pedidos")
            .hasAnyRole("CLIENTE", "ATENDENTE", "GERENTE", "ADMIN")

           
            .anyRequest().denyAll()
        );

        http.oauth2ResourceServer(oauth2 -> oauth2

            .authenticationEntryPoint(erroAutenticacao)

            .accessDeniedHandler(erroPermissao)

            .jwt(jwt -> jwt
                .jwtAuthenticationConverter(
                    jwtAuthenticationConverter())
            )
        );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter converter =
                new JwtGrantedAuthoritiesConverter();

        converter.setAuthoritiesClaimName("roles");
        converter.setAuthorityPrefix("");

        JwtAuthenticationConverter jwtConverter =
                new JwtAuthenticationConverter();

        jwtConverter.setJwtGrantedAuthoritiesConverter(converter);

        return jwtConverter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }
}
