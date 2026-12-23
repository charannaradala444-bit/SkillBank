package com.skillbank.config;
import com.skillbank.service.SkillBankService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
@Component
public class DemoData implements CommandLineRunner {
    private final SkillBankService service;
    private final boolean demo;
    public DemoData(SkillBankService service,@Value("${skillbank.demo}") boolean demo){this.service=service;this.demo=demo;}
    @Override public void run(String... args){if(demo)service.seedDemo();}
}
