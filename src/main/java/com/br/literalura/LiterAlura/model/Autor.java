package com.br.literalura.LiterAlura.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "autor")
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) // nome não pode ser nulo no banco
    private String nome;

    private Integer nascimento;
    private Integer falecimento;

    @ManyToMany(mappedBy = "autores", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Livro> livros = new ArrayList<>();

    // Construtor padrão exigido pelo JPA
    protected Autor() {}

    public Autor(DadosAutor dadosAutor) {
        this.nome = dadosAutor.nome();
        this.nascimento = parseAno(dadosAutor.nascimento());
        this.falecimento = parseAno(dadosAutor.falecimento());
    }

    // Método utilitário para parse seguro
    private Integer parseAno(String valor) {
        try {
            return (valor != null && !valor.isBlank()) ? Integer.valueOf(valor) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Getters e Setters ------------------

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getNascimento() {
        return nascimento;
    }

    public void setNascimento(Integer nascimento) {
        this.nascimento = nascimento;
    }

    public Integer getFalecimento() {
        return falecimento;
    }

    public void setFalecimento(Integer falecimento) {
        this.falecimento = falecimento;
    }

    public List<Livro> getLivros() {
        return livros;
    }

    public void setLivros(List<Livro> livros) {
        this.livros = livros;
    }

    // Helper para manter relação bidirecional
    public void adicionarLivro(Livro livro) {
        this.livros.add(livro);
        livro.getAutores().add(this);
    }

    public void removerLivro(Livro livro) {
        this.livros.remove(livro);
        livro.getAutores().remove(this);
    }

    // toString para debug
    @Override
    public String toString() {
        return "Autor{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", nascimento=" + nascimento +
                ", falecimento=" + falecimento +
                '}';
    }
}
