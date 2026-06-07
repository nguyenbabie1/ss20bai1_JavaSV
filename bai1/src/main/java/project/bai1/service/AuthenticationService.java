package project.bai1.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import project.bai1.dto.AuthResponse;
import project.bai1.dto.LoginRequest;
import project.bai1.dto.RefreshRequest;
import project.bai1.entity.Employee;
import project.bai1.entity.Token;
import project.bai1.entity.TokenType;
import project.bai1.respository.EmployeeRepository;
import project.bai1.respository.TokenRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee = employeeRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        String accessToken =
                jwtService.generateAccessToken(employee);

        String refreshToken =
                jwtService.generateRefreshToken(employee);

        saveToken(
                employee,
                accessToken,
                TokenType.ACCESS
        );

        saveToken(
                employee,
                refreshToken,
                TokenType.REFRESH
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public AuthResponse refreshToken(RefreshRequest request) {

        Token refreshToken = tokenRepository
                .findByTokenValue(request.getRefreshToken())
                .orElseThrow(() ->
                        new RuntimeException("Refresh token not found"));

        if (refreshToken.getRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }

        if (refreshToken.getExpired()) {
            throw new RuntimeException("Refresh token expired");
        }

        if (refreshToken.getTokenType() != TokenType.REFRESH) {
            throw new RuntimeException("Invalid token type");
        }

        Employee employee = refreshToken.getEmployee();

        String newAccessToken =
                jwtService.generateAccessToken(employee);

        saveToken(
                employee,
                newAccessToken,
                TokenType.ACCESS
        );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .build();
    }

    @Transactional
    public void logout(Long employeeId) {

        List<Token> validTokens =
                tokenRepository
                        .findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(
                                employeeId
                        );

        validTokens.stream()
                .forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });

        tokenRepository.saveAll(validTokens);

        SecurityContextHolder.clearContext();
    }

    private void saveToken(
            Employee employee,
            String jwtToken,
            TokenType tokenType
    ) {

        Token token = Token.builder()
                .employee(employee)
                .tokenValue(jwtToken)
                .tokenType(tokenType)
                .expired(false)
                .revoked(false)
                .build();

        tokenRepository.save(token);
    }
}
