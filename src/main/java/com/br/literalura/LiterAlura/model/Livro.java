package com.br.literalura.LiterAlura.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "livro")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) // título não pode ser nulo
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 5) // idioma salvo como código (ex: "PT", "EN")
    private Idiomas idioma;

    @Column(name = "downloads")
    private int numeroDownloads;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "livro_autor",
            joinColumns = @JoinColumn(name = "livro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id")
    )
    private List<Autor> autores = new ArrayList<>();

    // Construtor padrão exigido pelo JPA
    protected Livro() {}

    // Construtor a partir do DTO
    public Livro(DadosLivro dadosLivro) {
        this.titulo = dadosLivro.titulo();
        this.numeroDownloads = dadosLivro.numeroDownloads();

        // Pega o primeiro idioma válido (caso a API traga múltiplos)
        this.idioma = dadosLivro.idiomasSeguros().stream()
                .findFirst()
                .flatMap(Idiomas::fromCodigo)
                .orElse(null);

        // Mapeia os autores do DTO para entidades Autor
        dadosLivro.autoresSeguros().forEach(dadosAutor -> this.autores.add(new Autor(dadosAutor)));
    }

    // Métodos auxiliares para manter bidirecionalidade
    public void adicionarAutor(Autor autor) {
        this.autores.add(autor);
        autor.getLivros().add(this);
    }

    public void removerAutor(Autor autor) {
        this.autores.remove(autor);
        autor.getLivros().remove(this);
    }

    // Getters e Setters -----------------
    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Idiomas getIdioma() {
        return idioma;
    }

    public void setIdioma(Idiomas idioma) {
        this.idioma = idioma;
    }

    public int getNumeroDownloads() {
        return numeroDownloads;
    }

    public void setNumeroDownloads(int numeroDownloads) {
        this.numeroDownloads = numeroDownloads;
    }

    public List<Autor> getAutores() {
        return autores;
    }

    public void setAutores(List<Autor> autores) {
        this.autores = autores;
    }

    // Equals e HashCode (importante para coleções e JPA)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Livro livro)) return false;
        return Objects.equals(id, livro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // Para debug/log
    @Override
    public String toString() {
        return "Livro{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", idioma=" + idioma +
                ", numeroDownloads=" + numeroDownloads +
                '}';
    }
}
