package com.springsecurity.rolebased.Repository;

import com.springsecurity.rolebased.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);

}
