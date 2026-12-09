package com.project.Insurance.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Insurance API is running";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
