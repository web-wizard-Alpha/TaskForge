package com.TaskForge.Project.controller;

import com.TaskForge.Project.dto.RegisterRequest;
import com.TaskForge.Project.dto.UpdateUserRequest;
import com.TaskForge.Project.dto.UserResponse;
import com.TaskForge.Project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerResponse(@Valid @RequestBody RegisterRequest request){
        UserResponse userResponse=userService.registeruser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestBody RegisterRequest request){
        List<UserResponse> userResponse=userService.getAllUsers();

        return ResponseEntity.ok(userResponse);
    }
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@RequestBody RegisterRequest request,
                                                    @PathVariable Long id){
        UserResponse userResponse=userService.getUserById(id);
        return ResponseEntity.ok(userResponse);
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateUserRequest request){
        UserResponse userResponse=userService.updateUser(id, request);
        return ResponseEntity.ok(userResponse);
    }
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> PartiallyupdateUser(@PathVariable Long id,
                                                            @Valid @RequestBody UpdateUserRequest request) {
        UserResponse updatedUser = userService.patchUser(id, request);
         return ResponseEntity.ok(updatedUser);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<UserResponse> DeleteUser(@PathVariable Long id){
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
