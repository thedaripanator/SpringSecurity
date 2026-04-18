package com.springsecurity.rolebased.Controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/home")
    public String home() {
        return "Welcome Home";
    }

    @GetMapping("/user")
    public String user() {
        return "User Access";
    }

    @GetMapping("/admin")
    public String admin() {
        return "Admin Access";
    }
}

