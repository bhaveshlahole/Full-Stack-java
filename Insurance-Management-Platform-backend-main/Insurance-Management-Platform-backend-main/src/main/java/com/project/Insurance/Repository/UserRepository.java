package com.project.Insurance.Repository;

import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findByRoleNot(Role role);
    List<User> findByRoleAndActive(Role role, boolean active);
    List<User> findByActive(boolean active);
    List<User> findByNameContainingIgnoreCaseAndRole(String name, Role role);
}
