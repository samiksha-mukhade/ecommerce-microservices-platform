package com.ecommerce.user_service.service.impl;


import com.ecommerce.user_service.DTO.UserRequestDto;
import com.ecommerce.user_service.DTO.UserResponseDto;

import java.util.List;

public interface IUserService {
     UserResponseDto createUser(UserRequestDto request);
     List<UserResponseDto> getAllUsers();
     UserResponseDto getUserById(Long id);
     void deleteById(Long id);
     UserResponseDto updateUser(Long id,UserRequestDto requestDto);

}
