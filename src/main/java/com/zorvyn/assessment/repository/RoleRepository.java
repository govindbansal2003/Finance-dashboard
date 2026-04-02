package com.zorvyn.assessment.repository;

import com.zorvyn.assessment.entity.Role;
import com.zorvyn.assessment.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
