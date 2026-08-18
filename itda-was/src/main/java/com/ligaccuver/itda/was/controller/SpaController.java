package com.ligaccuver.itda.was.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping(value = {
        "/login",
        "/register",
        "/sharing",
        "/sharing/**"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
