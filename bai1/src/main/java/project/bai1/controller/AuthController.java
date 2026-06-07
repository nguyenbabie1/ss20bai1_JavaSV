package project.bai1.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import project.bai1.dto.AuthResponse;
import project.bai1.dto.LoginRequest;
import project.bai1.dto.RefreshRequest;
import project.bai1.service.AuthenticationService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request
    ) {
        return authenticationService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @RequestBody RefreshRequest request
    ) {
        return authenticationService.refreshToken(request);
    }
}
