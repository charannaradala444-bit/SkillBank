package com.skillbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class SkillBankApplication {
    private static final Logger log = LoggerFactory.getLogger(SkillBankApplication.class);
    public static void main(String[] args) { SpringApplication.run(SkillBankApplication.class,args); }
    @EventListener(ApplicationReadyEvent.class)
    public void ready(ApplicationReadyEvent event) {
        log.info("SkillBank MVC ready! Open http://127.0.0.1:{}",event.getApplicationContext().getEnvironment().getProperty("server.port","8080"));
    }
}
