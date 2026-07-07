package com.trinh.novelshop.repository;

import com.trinh.novelshop.model.security.Role;
import com.trinh.novelshop.model.security.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
