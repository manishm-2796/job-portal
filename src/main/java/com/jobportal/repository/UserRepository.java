package com.jobportal.repository;

import com.jobportal.entity.RoleName;
import com.jobportal.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link User} entities.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = "role")
    Optional<User> findWithRoleByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleName(RoleName roleName);
}
