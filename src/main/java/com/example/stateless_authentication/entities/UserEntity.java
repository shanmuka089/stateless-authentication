package com.example.stateless_authentication.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "USERS_TABLE")
public class UserEntity
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;
    
    private String username;
    
    private String email;
    
    private String password;
    
    @ManyToMany(cascade = CascadeType.PERSIST)
    @JoinTable(name = "USER_ROLES",
               joinColumns = @JoinColumn(name = "user_id"),
               inverseJoinColumns = @JoinColumn(name = "role_id"))
    private List<RoleEntity> roles;
    
    private String isEnabled;
    
}
