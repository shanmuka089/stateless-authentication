package com.example.stateless_authentication.entities;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.hibernate.validator.constraints.Length;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class UserDto
{
    private String username;
    
    @NotEmpty
    @Length(min = 8, max = 20)
    private String password;
    
    @NotEmpty
    @Email
    private String email;

}
