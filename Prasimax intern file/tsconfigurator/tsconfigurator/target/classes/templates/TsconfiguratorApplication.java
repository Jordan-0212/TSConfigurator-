package com.mycompany.tsconfigurator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class TsconfiguratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(TsconfiguratorApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UserRepository repo){
        return args -> {
            User u = new User();
            u.setUsername("bambang");
            u.setPassword("mawar");
            repo.save(u);
        };
    }

}
