package com.nefedov.file_storage.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/files", "/files/**", "/login", "/registration"})
    public String index() {
        return "forward:/index.html";
    }
}
