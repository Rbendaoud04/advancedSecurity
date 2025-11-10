package com.rbd.advancedsecurity;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@EnableAsync
@OpenAPIDefinition(
        info = @Info(
                title = "User API",
                version = "1.0",
                description = "API for managing users",
                contact = @Contact(name = "RBD", email = "rachid@rbd.com")
        ),
        servers = @Server(url = "http://localhost:8080", description = "Local Server")
)
@SpringBootApplication
public class AdvancedSecurityApplication {


    public static void main(String[] args) {
//        System.setProperty("socksProxyHost", "10.0.0.1");
//        System.setProperty("socksProxyPort", "8080");

        SpringApplication.run(AdvancedSecurityApplication.class, args);
//        System.out.println(new BCryptPasswordEncoder().encode("admin123"));
    }

}
