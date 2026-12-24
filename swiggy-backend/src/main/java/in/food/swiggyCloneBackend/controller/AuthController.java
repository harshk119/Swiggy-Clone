package in.food.swiggyCloneBackend.controller;

import in.food.swiggyCloneBackend.dto.LoginRequest;
import in.food.swiggyCloneBackend.dto.LoginResponse;
import in.food.swiggyCloneBackend.dto.OwnerRegisterRequest;
import in.food.swiggyCloneBackend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/staff/login")
    public LoginResponse staffLogin(@Valid @RequestBody LoginRequest request){
    return authService.staffLogin(request);}

    @PostMapping("/owner/register")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse ownerRegister(
            @Valid @RequestBody OwnerRegisterRequest request) {

        return authService.ownerRegister(request);
    }
}


