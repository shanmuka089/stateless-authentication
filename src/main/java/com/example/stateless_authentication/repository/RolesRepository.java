package com.example.stateless_authentication.repository;

import com.example.stateless_authentication.entities.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolesRepository extends JpaRepository<RoleEntity, Long>
{

}
