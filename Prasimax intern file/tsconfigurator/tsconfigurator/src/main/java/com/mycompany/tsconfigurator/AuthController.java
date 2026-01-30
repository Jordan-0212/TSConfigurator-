package com.mycompany.tsconfigurator;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository repo;

    public AuthController(UserRepository repo){
        this.repo = repo;
    }

    @PostMapping("/login")
    public String login(@RequestBody User req){

        User user = repo.findByUsername(req.getUsername());

        if(user == null)
            return "USER NOT FOUND";

        if(!user.getPassword().equals(req.getPassword()))
            return "WRONG PASSWORD";

        return "LOGIN SUCCESS";
    }
}
