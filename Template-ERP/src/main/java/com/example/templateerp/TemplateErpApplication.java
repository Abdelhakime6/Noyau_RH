package com.example.templateerp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TemplateErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(TemplateErpApplication.class, args);

    }
//    @Bean
//    CommandLineRunner init(UserRepository userRepository) {
//        return args -> {
//            if (userRepository.count() == 0) {
//                Stream.of("John", "Julie", "Jennifer", "Helen", "Rachel").forEach(name -> {
//                    User user = new User();
//                    user.se(name);
//                    user.setEmail(name.toLowerCase() + "@domain.com"); // fixed email, OK because it only runs once
//                    user.setPassword("123456"); // plaintext OK for dev
//                    userRepository.save(user);
//                });
//            }
//
//            userRepository.findAll().forEach(System.out::println);
//        };
//    }




}