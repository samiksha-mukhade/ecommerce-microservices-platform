package com.ecommerce.user_service.controller;


import com.ecommerce.user_service.DTO.UserRequestDto;
import com.ecommerce.user_service.DTO.UserResponseDto;
import com.ecommerce.user_service.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto requestDto){
        UserResponseDto responseDto=userService.createUser(requestDto);
        return new ResponseEntity<>(responseDto,HttpStatus.CREATED);
    }
    @GetMapping
    public ResponseEntity<List<UserResponseDto>>getAllUsers(){
        List<UserResponseDto>userResponseDtoList=userService.getAllUsers();
        return ResponseEntity.ok(userResponseDtoList);
    }
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto>getUserById(@PathVariable Long id){
        UserResponseDto responseDto=userService.getUserById(id);
        return ResponseEntity.ok(responseDto);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteById(@PathVariable Long id){
        userService.deleteById(id);
        return ResponseEntity.ok("User deleted successfully...");
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto>updateUserById(@PathVariable Long id,
                                                         @RequestBody UserRequestDto requestDto){
        UserResponseDto responseDto=userService.updateUser(id,requestDto);
        return ResponseEntity.ok(responseDto);
    }
}
