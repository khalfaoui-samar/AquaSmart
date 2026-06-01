package com.project.backend.service;

import com.project.backend.entites.Culture;
import com.project.backend.repository.CultureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private CultureRepository cultureRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Initialize Cultures if empty
        if (cultureRepository.count() == 0) {
            List<String> typesCultures = List.of(
                    "tomate",
                    "menthe",
                    "basilic",
                    "fraise",
                    "persil",
                    "concombre",
                    "laitue",
                    "blé",
                    "maïs",
                    "salade",
                    "gazon"
            );
            for (String tc : typesCultures) {
                Culture c = Culture.fromType(tc);
                cultureRepository.save(c);
            }
        }
    }
}
