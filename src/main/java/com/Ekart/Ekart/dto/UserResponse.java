package com.Ekart.Ekart.dto;

import com.Ekart.Ekart.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String mobileNumber;
    private Role role;
}
