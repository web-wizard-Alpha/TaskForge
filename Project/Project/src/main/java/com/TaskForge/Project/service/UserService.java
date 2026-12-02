package com.TaskForge.Project.service;

import com.TaskForge.Project.Entity.Role;
import com.TaskForge.Project.Entity.User;
import com.TaskForge.Project.Repository.UserRepository;
import com.TaskForge.Project.dto.RegisterRequest;
import com.TaskForge.Project.dto.UpdateUserRequest;
import com.TaskForge.Project.dto.UserResponse;
import com.TaskForge.Project.exception.UserNotFoundException;
import com.TaskForge.Project.exception.userAlreadyExistsException;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    @Transactional
    public UserResponse registeruser(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new UserNotFoundException(
                    "Email is already Registered"
            );
        }
        if(userRepository.existsByUsername(request.username())){
            throw new userAlreadyExistsException(
                    "Username is already taken"
            );
        }
        User user=new User();
        user.setEmail(request.email());
        user.setUsername(request.username());
        user.setPassword( passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(Role.MEMBER);
        User saveduser=userRepository.save(user);
        return new UserResponse(
                saveduser.getId(),
                saveduser.getUsername(),
                saveduser.getEmail(),
                saveduser.getFullName(),
                saveduser.getRole(),
                saveduser.getCreatedAt()
        );
    }
    public List<UserResponse> getAllUsers(){
        return userRepository.findAll().stream().map(user -> new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getFullName(),
                        user.getRole(),
                        user.getCreatedAt()
                ))
                .toList();
    }
    private UserResponse ConvertToResponse(User user) {
        return new UserResponse(user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt());
    }
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + id
                        )
                );
        return ConvertToResponse(user);
    }
    public UserResponse updateUser(Long id , @Valid UpdateUserRequest request){
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + id
                        )
                );
        if(request.username()==null || request.email()==null||
        request.username().isBlank()|| request.email().isBlank()||
        request.fullName()==null|| request.fullName().isBlank()){
            throw new IllegalArgumentException(
                    "All Methods Requires PUT"
            );
        }
        String username= request.username().trim();
        String email= request.email().trim().toLowerCase(Locale.ROOT);
        String FullName= request.fullName().trim();

        userRepository.existsByUsernameAndIdNot(username, id);
        userRepository.existsByEmailAndIdNot(email, id);

        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(FullName);

        User updateuser=userRepository.save(user);

        return ConvertToResponse(updateuser);
    }


    @Transactional
    public UserResponse patchUser(Long id, @Valid UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with ID: " + id
                        )
                );
        boolean hasUpdate = false;
        if (request.username() != null) {
            if (request.username().isBlank()) {
                throw new IllegalArgumentException(
                        "Username cannot be blank"
                );
            }
            String username = request.username().trim();

            if (userRepository.existsByUsernameAndIdNot(username, id)) {
                throw new userAlreadyExistsException(
                        "Username is already taken!"
                );
            }
            user.setUsername(username);
            hasUpdate = true;
        }
        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new IllegalArgumentException(
                        "Email cannot be blank"
                );
            }
            String email = request.email().trim().toLowerCase();

            if (userRepository.existsByEmailAndIdNot(email, id)) {
                throw new userAlreadyExistsException(
                        "Email is already registered!"
                );
            }

            user.setEmail(email);
            hasUpdate = true;
        }
        if (request.fullName() != null) {
            if (request.fullName().isBlank()) {
                throw new IllegalArgumentException(
                        "Full name cannot be blank"
                );
            }
            user.setFullName(request.fullName().trim());
            hasUpdate = true;
        }
        if (!hasUpdate) {
            throw new IllegalArgumentException(
                    "At least one field must be provided"
            );
        }
        User updatedUser = userRepository.save(user);
        return ConvertToResponse(updatedUser);
    }

    public void deleteUser(Long id){
        User user=userRepository.findById(id).orElseThrow(()->
                new UserNotFoundException(
                        "User Not Found Exception"+id
                )
        );
        userRepository.delete(user);
    }

}
