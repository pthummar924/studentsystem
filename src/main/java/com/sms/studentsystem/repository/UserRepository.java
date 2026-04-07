package com.sms.studentsystem.repository;

import com.sms.studentsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // select case when count(*) > 0 then true else false end from user as u where u.username = :name;
    boolean existsByUsername(String name);

    Optional<User> findByUsername(String name);
}
