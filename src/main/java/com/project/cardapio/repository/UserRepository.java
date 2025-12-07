package com.project.cardapio.repository;

import com.project.cardapio.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String > {
    Optional<User> findByLogin(String login);
}
