package in.food.swiggyCloneBackend.controller;

import org.springframework.web.bind.annotation.*;

@RestController
public class TestController {

    @GetMapping("/api/admin/ping")
    public String adminPing() {
        return "ok";
    }

    @GetMapping("/api/owner/ping")
    public String ownerPing() {
        return "ok";
    }
}