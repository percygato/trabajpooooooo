package pe.edu.iestpaacd.cna.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import pe.edu.iestpaacd.cna.repository.UsuarioRepository;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
                // API sin cookies de sesion: las credenciales viajan en la cabecera Authorization
                .csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.DELETE, "/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/programas/**", "/api/admin/convocatorias/**").hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "OPERADOR")
                        .anyRequest().permitAll())
                // Sin cabecera WWW-Authenticate para que el navegador no abra su propia ventana de login
                .httpBasic(b -> b.authenticationEntryPoint((req, res, e) -> res.sendError(401)))
                .build();
    }

    @Bean
    UserDetailsService usuarios(UsuarioRepository repo) {
        return nombre -> repo.findByUsuario(nombre)
                .map(u -> User.withUsername(u.getUsuario()).password(u.getPassword())
                        .roles(u.getRol()).disabled(!u.isEstado()).build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }
}
