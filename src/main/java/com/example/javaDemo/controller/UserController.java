
package com.example.javaDemo.controller;

import com.example.javaDemo.entity.User;
import com.example.javaDemo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
//@CrossOrigin(origins = {
//        "http://localhost:5173",
//        "https://medislot-smoky.vercel.app"
//})
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register API
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody User user) {

        User registeredUser = userService.register(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registeredUser);
    }

    // Login API
    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody User user) {

        User loggedInUser = userService.login(
                user.getUsername(),
                user.getPassword()
        );

        return ResponseEntity.ok(loggedInUser);
    }
}
