package com.springsecurity.form3.Repository;


import com.springsecurity.form3.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HomeRepository extends JpaRepository<User,Long> {
    User findByUsername(String username);
}
