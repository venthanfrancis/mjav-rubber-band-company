package com.mjav.rubberband.repository;

import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserAccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByAccountStatus(UserAccountStatus accountStatus);

    boolean existsByEmail(String email);
}
