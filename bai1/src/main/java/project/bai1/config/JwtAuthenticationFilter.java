package project.bai1.config;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import project.bai1.entity.Employee;
import project.bai1.entity.Token;
import project.bai1.respository.EmployeeRepository;
import project.bai1.respository.TokenRepository;
import project.bai1.service.JwtService;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);

        String username = jwtService.extractUsername(jwt);

        if (username != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            Employee employee = employeeRepository
                    .findByUsername(username)
                    .orElse(null);

            Token token = tokenRepository
                    .findByTokenValue(jwt)
                    .orElse(null);

            boolean validToken =
                    token != null &&
                            !token.getExpired() &&
                            !token.getRevoked();

            if (employee != null &&
                    jwtService.isTokenValid(jwt, employee) &&
                    validToken) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                employee,
                                null,
                                employee.getRoles()
                                        .stream()
                                        .map(role ->
                                                new org.springframework.security.core.authority.SimpleGrantedAuthority(role.getName()))
                                        .toList()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
