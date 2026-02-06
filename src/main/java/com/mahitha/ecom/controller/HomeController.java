package com.mahitha.ecom.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class HomeController {

    public String home() {
        return "Spring Boot App is running on Azure!";
    }

}
