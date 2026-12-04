package com.group12.socialmedia.repository;

import com.group12.socialmedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    java.util.List<User> findByFnameContainingIgnoreCaseOrLnameContainingIgnoreCase(String fname, String lname);

}
