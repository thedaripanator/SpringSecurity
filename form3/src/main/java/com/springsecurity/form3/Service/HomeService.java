package com.springsecurity.form3.Service;

import com.springsecurity.form3.Model.User;
import com.springsecurity.form3.Repository.HomeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class HomeService {
    @Autowired
    private HomeRepository repo;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public void register(User user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        repo.save(user);
    }


}
