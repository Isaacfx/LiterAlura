package com.br.literalura.LiterAlura.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO para desserialização dos livros da API Gutendex.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DadosLivro(
        @JsonAlias("title") String titulo,
        @JsonAlias("authors") List<DadosAutor> autores,
        @JsonAlias("languages") List<String> idiomas,
        @JsonAlias("download_count") int numeroDownloads
) {

    /**
     * Retorna a lista de autores de forma segura (sem null).
     */
    public List<DadosAutor> autoresSeguros() {
        return autores != null ? autores : Collections.emptyList();
    }

    /**
     * Retorna a lista de idiomas de forma segura (sem null).
     */
    public List<String> idiomasSeguros() {
        return idiomas != null ? idiomas : Collections.emptyList();
    }

    /**
     * Concatena os nomes dos autores ou retorna "Desconhecido" caso vazio.
     */
    public String nomesAutores() {
        return autoresSeguros().stream()
                .map(DadosAutor::nome)
                .collect(Collectors.joining(", ", "", ""))
                .trim()
                .replaceAll(",$", ""); // evita vírgula sobrando
    }

    @Override
    public String toString() {
        String autoresFormatados = nomesAutores().isBlank() ? "Desconhecido" : nomesAutores();
        String idiomasFormatados = idiomasSeguros().isEmpty() ? "Não informado" : String.join(", ", idiomasSeguros());

        return """
                -------------- Livro ----------------
                Título: %s
                Autor(es): %s
                Idioma(s): %s
                Número de Downloads: %d
                --------------------------------------
                """.formatted(titulo, autoresFormatados, idiomasFormatados, numeroDownloads);
    }
}
