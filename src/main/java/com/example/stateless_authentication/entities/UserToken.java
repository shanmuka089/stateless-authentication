package com.example.stateless_authentication.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class UserToken
{
    private String email;
    private String username;
    private List<String> roles;
    private Long creation;
    private Long expiration;
    private boolean isEnabled;
}
