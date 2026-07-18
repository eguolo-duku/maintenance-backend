package com.eguolo.maintenance.dto.request;

import com.eguolo.maintenance.entity.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!]).+$",
             message = "Password must contain at least one uppercase letter, one digit, and one special character")
    private String password;

    @Size(max = 20)
    private String phone;

    @Size(max = 100)
    private String department;

    private Role role = Role.STUDENT;
}
