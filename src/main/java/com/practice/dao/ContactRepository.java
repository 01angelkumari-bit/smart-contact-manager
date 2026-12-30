package com.practice.dao;

import com.practice.entities.Contact;
import com.practice.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Integer> {

    // Fetch contacts belonging to a particular user
    List<Contact> findByUserOrderByCidDesc(User user);
    Optional<Contact> findByCidAndUser(int cid, User user);
}