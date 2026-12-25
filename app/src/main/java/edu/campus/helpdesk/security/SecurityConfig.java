package edu.campus.helpdesk.security;

import edu.campus.helpdesk.HelpdeskProperties;
import edu.campus.helpdesk.repo.UserRepository;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/** Who may open which address. Ownership and assignment are checked in the service layer. */
@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, LoginAuthenticationProvider provider,
            UserRepository users, HelpdeskProperties properties, Clock clock) throws Exception {
        http
            .authenticationProvider(provider)
            .authorizeHttpRequests(requests -> requests
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers("/login", "/css/**", "/js/**", "/error").permitAll()
                .requestMatchers("/tickets", "/tickets/new", "/notifications/**").hasRole("REPORTER")
                .requestMatchers("/agent/**").hasRole("AGENT")
                .requestMatchers("/manager/**").hasRole("MANAGER")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .successHandler(startSession(clock))
                .failureHandler((request, response, refused) -> response.sendRedirect(request.getContextPath()
                        + (refused instanceof DisabledException ? "/login?inactive" : "/login?error"))))
            .logout(logout -> logout.logoutSuccessUrl("/login?loggedout"))
            .exceptionHandling(errors -> errors.accessDeniedHandler(denyOrAskToLogIn()))
            .addFilterBefore(new SessionGuardFilter(users, properties, clock), AuthorizationFilter.class);
        return http.build();
    }

    private static AuthenticationSuccessHandler startSession(Clock clock) {
        return (request, response, authentication) -> {
            SessionGuardFilter.recordActivity(request.getSession(), clock.instant());
            response.sendRedirect(request.getContextPath() + "/");
        };
    }

    /** A form sent after the session has ended has no valid CSRF token: that user needs the login page. */
    private static AccessDeniedHandler denyOrAskToLogIn() {
        return (request, response, denied) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof CurrentUser) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
            } else {
                response.sendRedirect(request.getContextPath() + "/login?expired");
            }
        };
    }
}
