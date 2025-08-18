package com.br.literalura.LiterAlura.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO para desserialização de autores da API Gutendex.
 * Utiliza record para ser imutável e direto.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DadosAutor(
        @JsonAlias("name") String nome,
        @JsonAlias("birth_year") String nascimento,
        @JsonAlias("death_year") String falecimento
) {

    /**
     * Retorna o ano de nascimento como Integer, caso válido.
     */
    public Integer nascimentoComoInteiro() {
        return parseAno(nascimento);
    }

    /**
     * Retorna o ano de falecimento como Integer, caso válido.
     */
    public Integer falecimentoComoInteiro() {
        return parseAno(falecimento);
    }

    /**
     * Método utilitário para converter String em Integer de forma segura.
     */
    private Integer parseAno(String valor) {
        try {
            return (valor != null && !valor.isBlank()) ? Integer.valueOf(valor) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
