package com.ecommerce.user_service.DTO;


import com.ecommerce.user_service.entity.UserRole;
import lombok.Data;

@Data
public class UserResponseDto {
    private String id; // किंवा Long id (कोर्सनुसार)
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private UserRole role;
    private AddressDto address;
}
