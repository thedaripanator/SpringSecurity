package com.security.learningsecurity.Controller;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {


        @RequestMapping("/")
        public String home(){
        return "Hello World";
        }

        @RequestMapping("/public")
    public String publicHome(){
            return "Hello World Public";
        }

}
