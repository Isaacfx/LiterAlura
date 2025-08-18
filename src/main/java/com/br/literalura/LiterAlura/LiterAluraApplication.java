package com.br.literalura.LiterAlura;

import com.br.literalura.LiterAlura.principal.Principal;
import com.br.literalura.LiterAlura.repository.LivroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LiterAluraApplication implements CommandLineRunner {

    private final LivroRepository livroRepository;

    // Injeção via construtor (recomendado pelo Spring)
    public LiterAluraApplication(LivroRepository livroRepository) {
        this.livroRepository = livroRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(LiterAluraApplication.class, args);
    }

    @Override
    public void run(String... args) {
        Principal principal = new Principal(livroRepository);
        principal.exibirMenu();
    }
}
