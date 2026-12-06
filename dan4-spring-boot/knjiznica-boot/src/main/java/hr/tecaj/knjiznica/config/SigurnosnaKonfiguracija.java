package hr.tecaj.knjiznica.config;

import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security zamjenjuje ručnu prijavu (PrijavaServlet/Interceptor) iz Dana 2 i 3:
 * prijava/odjava, sesije, zaštita od CSRF-a, session fixation zaštita, sigurno hashiranje lozinki (bcrypt)...
 */
@Configuration
public class SigurnosnaKonfiguracija {

    @Bean
    public SecurityFilterChain sigurnost(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/knjige", "/knjige/{id:\\d+}", "/prijava", "/css/**", "/error").permitAll()
                .requestMatchers(PathRequest.toH2Console()).permitAll()
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                .requestMatchers("/knjige/*/obrisi").hasRole("ADMIN")
                .requestMatchers("/actuator/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            // HTML: prijava preko forme
            .formLogin(form -> form
                .loginPage("/prijava")
                .usernameParameter("korisnickoIme")
                .passwordParameter("lozinka")
                .defaultSuccessUrl("/knjige"))
            .logout(logout -> logout.logoutUrl("/odjava").logoutSuccessUrl("/knjige"))
            // REST: HTTP Basic autentikacija
            .httpBasic(Customizer.withDefaults())
            // REST API i H2 konzola ne koriste CSRF token
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
            // H2 konzola se prikazuje u <frame> elementima
            .headers(h -> h.frameOptions(f -> f.sameOrigin()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();   // zadano: bcrypt
    }

    @Bean
    public UserDetailsService korisnici(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMIN", "USER").build(),
                User.withUsername("polaznik").password(encoder.encode("java2026")).roles("USER").build());
    }
}
