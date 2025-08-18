package com.br.literalura.LiterAlura.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Enum que representa os idiomas disponíveis para os livros.
 * Cada constante usa o código da API Gutendex como chave.
 */
public enum Idiomas {
    EN("Inglês"),
    FR("Francês"),
    DE("Alemão"),
    FI("Finlandês"),
    ES("Espanhol"),
    IT("Italiano"),
    NL("Holandês"),
    PT("Português"),
    SV("Sueco"),
    DA("Dinamarquês");

    private final String descricao;

    Idiomas(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * Busca um idioma pelo nome legível (ex.: "Português").
     * @param texto Nome do idioma (ignorando maiúsculas/minúsculas).
     * @return Optional contendo o Idiomas encontrado, ou vazio se não houver.
     */
    public static Optional<Idiomas> fromDescricao(String texto) {
        return Arrays.stream(values())
                .filter(id -> id.descricao.equalsIgnoreCase(texto))
                .findFirst();
    }

    /**
     * Busca um idioma pelo código da API (ex.: "pt", "en").
     * @param codigo Código em minúsculo.
     * @return Optional contendo o Idiomas encontrado, ou vazio se não houver.
     */
    public static Optional<Idiomas> fromCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(id -> id.name().equalsIgnoreCase(codigo))
                .findFirst();
    }

    @Override
    public String toString() {
        return descricao + " (" + name().toLowerCase(Locale.ROOT) + ")";
    }
}
