package com.br.literalura.LiterAlura.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Collections;
import java.util.List;

/**
 * DTO para desserialização da resposta da API Gutendex.
 * Representa os metadados de paginação e os livros retornados.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DadosGutendex(
        @JsonAlias("count") Integer totalResultados,
        @JsonAlias("next") String proximaPagina,
        @JsonAlias("previous") String paginaAnterior,
        @JsonAlias("results") List<DadosLivro> resultados
) {

    /**
     * Retorna a lista de livros de forma segura,
     * nunca null (se a API não retornar resultados, devolve lista vazia).
     */
    public List<DadosLivro> resultadosSeguros() {
        return resultados != null ? resultados : Collections.emptyList();
    }

    /**
     * Indica se houve retorno de resultados.
     */
    public boolean temResultados() {
        return resultados != null && !resultados.isEmpty();
    }
}
