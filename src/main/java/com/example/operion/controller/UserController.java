package com.example.operion.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class UserController {

    @RequestMapping("/users")
    @ResponseBody
    public String GetAllUsers() {
        return "This endpoint is getting all the users in the table.";
    }
}