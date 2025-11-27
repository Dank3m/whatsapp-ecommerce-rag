package com.ecommerce.whatsapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class WhatsAppRagApplication {

    public static void main(String[] args) {
        SpringApplication.run(WhatsAppRagApplication.class, args);
    }
}
