package com.rishabh.Bookmyshowbackend.Repository;

import com.rishabh.Bookmyshowbackend.Enums.AccountStatus;
import com.rishabh.Bookmyshowbackend.Enums.Role;
import com.rishabh.Bookmyshowbackend.Models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmailIdIgnoreCase(String emailId);

    boolean existsByEmailIdIgnoreCase(String emailId);

    boolean existsByMobNo(String mobNo);

    User findUserByMobNo(String mobNo);

    Page<User> findByRole(Role role, Pageable pageable);

    Page<User> findByRoleAndStatus(Role role, AccountStatus status, Pageable pageable);

    long countByRole(Role role);

    long countByRoleAndStatus(Role role, AccountStatus status);
}
