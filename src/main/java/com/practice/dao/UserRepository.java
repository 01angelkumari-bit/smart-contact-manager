package com.practice.dao;

import com.practice.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    // Check whether an email already exists
    boolean existsByEmail(String email);

    // Find a user using their email
    User findByEmail(String email);

}