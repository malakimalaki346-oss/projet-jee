package com.musicschool;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class MusicSchoolApplication {

    public static void main(String[] args) {
        SpringApplication.run(MusicSchoolApplication.class, args);
        System.out.println("""
                
                ╔═══════════════════════════════════════════════════════╗
                ║     🎵 École de Musique Harmony - Démarrage Réussi 🎵  ║
                ║                                                        ║
                ║     Auteur: Malak Nait Haddou                          ║
                ║     Version: 1.0.0                                     ║
                ║     API disponible sur: http://localhost:8080/api      ║
                ║     H2 Console: http://localhost:8080/h2-console       ║
                ╚═══════════════════════════════════════════════════════╝
                """);
    }
}