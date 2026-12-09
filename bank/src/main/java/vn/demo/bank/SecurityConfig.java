package vn.demo.bank;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // true  = bật CSRF token (có bảo vệ)
    // false = tắt CSRF (dễ bị tấn công, chỉ dùng để demo)
    @Value("${demo.csrf.enabled:false}")
    private boolean csrfEnabled;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers("/css/**", "/login").permitAll()
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll())
            .logout(l -> l.logoutSuccessUrl("/login?logout"));

        if (!csrfEnabled) {
            http.csrf(csrf -> csrf.disable());
        }
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(AccountRepository repo) {
        return username -> repo.findByUsername(username)
            .map(a -> User.withUsername(a.getUsername()).password(a.getPassword()).roles("USER").build())
            .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));
    }
}
