package com.example.stateless_authentication.service;

import com.example.stateless_authentication.config.JwtUtils;
import com.example.stateless_authentication.entities.RoleEntity;
import com.example.stateless_authentication.entities.UserDto;
import com.example.stateless_authentication.entities.UserEntity;
import com.example.stateless_authentication.entities.UserToken;
import com.example.stateless_authentication.repository.RolesRepository;
import com.example.stateless_authentication.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService
{
    
   @Autowired
   private UserRepository userRepository;
   
   @Autowired
   private RolesRepository rolesRepository;
   
   @Autowired
   private JwtUtils jwtUtils;
   
   @Autowired
   private PasswordEncoder passwordEncoder;
   
   public void saveUser(UserDto userDto) {

       UserEntity userEntity = new UserEntity();
       userEntity.setEmail(userDto.getEmail());
       userEntity.setUsername(userDto.getUsername());
       userEntity.setPassword(passwordEncoder.encode(userDto.getPassword()));
      
        List<RoleEntity> roles = rolesRepository.findAll().stream().map(role -> {
           List<UserEntity> users = role.getUserEntity();
           if (users == null) {
               users = new java.util.ArrayList<>();
           }
           users.add(userEntity);
           role.setUserEntity(users);
           return role;
       }).collect(Collectors.toList());
         
       userEntity.setRoles(roles);
       userRepository.save(userEntity);
   }
   
   public String authenticateUser(UserDto userDto) {
         UserEntity userEntity = userRepository.findByEmail(userDto.getEmail()).orElseThrow(() -> new RuntimeException("User not found"));
         
         if (userEntity != null && passwordEncoder.matches(userDto.getPassword(), userEntity.getPassword())) {
              UserToken userToken = new UserToken();
              userToken.setUsername(userEntity.getUsername());
              userToken.setEmail(userEntity.getEmail());
              userToken.setRoles(userEntity.getRoles().stream().map(RoleEntity::getRoleName).collect(Collectors.toList()));
              userToken.setCreation(System.currentTimeMillis());
              userToken.setExpiration(System.currentTimeMillis() + 3600000);
              userToken.setEnabled(true);
              
              return jwtUtils.encodeToken(userToken);
         }
         throw new RuntimeException("Invalid email or password");
   }
    
}
