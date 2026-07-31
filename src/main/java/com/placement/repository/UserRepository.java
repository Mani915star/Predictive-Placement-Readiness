package com.placement.repository;

import com.placement.model.Role;
import com.placement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findByDepartmentContainingIgnoreCaseOrNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String dept, String name, String email);
}
