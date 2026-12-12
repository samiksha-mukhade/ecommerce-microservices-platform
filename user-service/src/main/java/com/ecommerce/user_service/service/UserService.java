package com.ecommerce.user_service.service;

import com.ecommerce.user_service.DTO.AddressDto;
import com.ecommerce.user_service.DTO.UserRequestDto;
import com.ecommerce.user_service.DTO.UserResponseDto;
import com.ecommerce.user_service.entity.Address;
import com.ecommerce.user_service.entity.User;
import com.ecommerce.user_service.repository.UserRepository;
import com.ecommerce.user_service.service.impl.IUserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService implements IUserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDto createUser(UserRequestDto request) {
        User user=new User();
        updateUserFromRequest(user,request);
        User savedUser=userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        User user=userRepository.findById(id)
                .orElseThrow(()->new RuntimeException("User is not found :"));
        return mapToUserResponse(user);
    }

    @Override
    public void deleteById(Long id) {
        User user=userRepository.findById(id)
                .orElseThrow(()->new RuntimeException("User is not found :"));
        userRepository.deleteById(id);
    }

    @Override
    public UserResponseDto updateUser(Long id, UserRequestDto requestDto) {
        User existingUser=userRepository.findById(id)
                .orElseThrow(()->new RuntimeException("User not found"));
        updateUserFromRequest(existingUser,requestDto);
        User updatedUser=userRepository.save(existingUser);
        return mapToUserResponse(updatedUser);
    }



    private void updateUserFromRequest(User user, UserRequestDto requestDto){
        user.setFirstName(requestDto.getFirstName());
        user.setLastName(requestDto.getLastName());
        user.setEmail(requestDto.getEmail());
        user.setPhone(requestDto.getPhone());
        if(requestDto.getAddress()!=null){
            Address address=user.getAddress()!=null?user.getAddress():new Address();
            address.setStreet(requestDto.getAddress().getStreet());
            address.setCity(requestDto.getAddress().getCity());
            address.setState(requestDto.getAddress().getState());
            address.setCountry(requestDto.getAddress().getCountry());
            address.setZipcode(requestDto.getAddress().getZipcode());
            user.setAddress(address);
        }

    }
    private UserResponseDto mapToUserResponse(User user){
        UserResponseDto response=new UserResponseDto();
        response.setId(String.valueOf(user.getId()));
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        if(user.getAddress()!=null){
            AddressDto addressDto=new AddressDto();
            addressDto.setCity(user.getAddress().getCity());
            addressDto.setCountry(user.getAddress().getCountry());
            addressDto.setState(user.getAddress().getState());
            addressDto.setStreet(user.getAddress().getStreet());
            addressDto.setZipcode(user.getAddress().getZipcode());
            response.setAddress(addressDto);
        }
        return response;
    }
}
