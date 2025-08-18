package com.br.literalura.LiterAlura.service;

import com.br.literalura.LiterAlura.model.*;
import com.br.literalura.LiterAlura.repository.AutorRepository;
import com.br.literalura.LiterAlura.repository.LivroRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LivroService {

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Transactional
    public void salvarLivro(DadosLivro dadosLivro) {

        // Verifica se o livro já existe
        Optional<Livro> livroOptional = livroRepository.findByTitulo(dadosLivro.titulo());
        if (livroOptional.isPresent()) {
            System.out.println("Livro já cadastrado: " + dadosLivro.titulo());
            return;
        }

        // Cria novo livro
        Livro livro = new Livro();
        livro.setTitulo(dadosLivro.titulo());
        livro.setDownloads(dadosLivro.numeroDownloads());

        // Tratamento seguro do idioma
        if (dadosLivro.idioma() != null && !dadosLivro.idioma().isEmpty()) {
            try {
                livro.setIdioma(Idiomas.valueOf(dadosLivro.idioma().get(0)));
            } catch (IllegalArgumentException e) {
                System.out.println("Idioma desconhecido: " + dadosLivro.idioma().get(0));
                livro.setIdioma(null);
            }
        }

        // Mapeia autores do DTO para a entidade
        List<Autor> autores = dadosLivro.autor().stream().map(dadosAutor -> {
            Autor autor = autorRepository.findByNome(dadosAutor.nome())
                    .orElseGet(() -> {
                        Autor novo = new Autor();
                        novo.setNome(dadosAutor.nome());
                        try {
                            novo.setNascimento(Integer.valueOf(dadosAutor.nascimento()));
                        } catch (NumberFormatException e) {
                            novo.setNascimento(null);
                        }
                        try {
                            novo.setFalecimento(Integer.valueOf(dadosAutor.falecimento()));
                        } catch (NumberFormatException e) {
                            novo.setFalecimento(null);
                        }
                        return novo;
                    });
            return autor;
        }).collect(Collectors.toList());

        autorRepository.saveAll(
                autores.stream().filter(a -> a.getId() == null).collect(Collectors.toList())
        );

        livro.setAutores(autores);
        livroRepository.save(livro);
    }

    @Transactional(readOnly = true)
    public List<String> listarLivros() {
        return livroRepository.findAll().stream().map(this::formatarLivro).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<String> listarLivrosPorIdioma(String idioma) {
        return livroRepository.listarLivrosPorIdiomas(idioma).stream()
                .map(this::formatarLivro)
                .collect(Collectors.toList());
    }

    public Optional<Livro> buscarLivroPeloTitulo(String titulo) {
        return livroRepository.findByTitulo(titulo);
    }

    // Método auxiliar para formatar livro
    private String formatarLivro(Livro livro) {
        String autores = livro.getAutores().stream()
                .map(Autor::getNome)
                .collect(Collectors.joining(", "));

        return "-------------- Livro ----------------\n" +
                "Título: " + livro.getTitulo() + "\n" +
                "Autores: " + autores + "\n" +
                "Idioma: " + (livro.getIdioma() != null ? livro.getIdioma().getIdioma() : "Desconhecido") + "\n" +
                "Número de Downloads: " + livro.getDownloads() + "\n" +
                "--------------------------------------";
    }
}
