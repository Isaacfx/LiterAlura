package com.br.literalura.LiterAlura.principal;

import com.br.literalura.LiterAlura.model.DadosGutendex;
import com.br.literalura.LiterAlura.model.DadosLivro;
import com.br.literalura.LiterAlura.model.Idiomas;
import com.br.literalura.LiterAlura.service.AutorService;
import com.br.literalura.LiterAlura.service.ConsumoAPI;
import com.br.literalura.LiterAlura.service.ConverteDados;
import com.br.literalura.LiterAlura.service.LivroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class Principal {

    private final Scanner leitura = new Scanner(System.in);
    private final ConsumoAPI consumo;
    private final ConverteDados conversor;
    private final LivroService livroService;
    private final AutorService autorService;

    private static final String ENDERECO = "https://gutendex.com/books/?search=";

    @Autowired
    public Principal(ConsumoAPI consumo, ConverteDados conversor,
                     LivroService livroService, AutorService autorService) {
        this.consumo = consumo;
        this.conversor = conversor;
        this.livroService = livroService;
        this.autorService = autorService;
    }

    public void exibirMenu() {
        int opcao;
        do {
            System.out.println("""
                    ----------------------------
                    Escolha uma opção:
                    1 - Buscar livro pelo título
                    2 - Listar livros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos em um determinado ano
                    5 - Listar livros por idioma
                    0 - Sair
                    ----------------------------
                    """);

            opcao = lerInteiro("Digite sua escolha: ");
            switch (opcao) {
                case 1 -> buscarLivro();
                case 2 -> listarLivros();
                case 3 -> listarTodosAutores();
                case 4 -> listarAutoresPorAno();
                case 5 -> listarLivrosPorIdioma();
                case 0 -> System.out.println("Saindo... Programa finalizado!");
                default -> System.out.println("❌ Opção inválida!");
            }
        } while (opcao != 0);
    }

    private void buscarLivro() {
        System.out.print("Digite o nome do livro que deseja buscar: ");
        String nomeLivro = leitura.nextLine().trim();

        String dados = consumo.obterDados(ENDERECO + nomeLivro.replace(" ", "%20"));
        DadosGutendex dadosGutendex = conversor.obterDados(dados, DadosGutendex.class);

        if (dadosGutendex.results() == null || dadosGutendex.results().isEmpty()) {
            System.out.println("❌ Nenhum livro encontrado.");
            return;
        }

        dadosGutendex.results().forEach(dadosLivro -> {
            System.out.println(dadosLivro);
            livroService.buscarLivroPeloTitulo(dadosLivro.titulo())
                    .ifPresentOrElse(
                            l -> System.out.println("⚠️ Livro já cadastrado."),
                            () -> {
                                livroService.salvarLivro(dadosLivro);
                                System.out.println("✅ Livro cadastrado com sucesso.");
                            }
                    );
        });
    }

    private void listarLivros() {
        List<String> livros = livroService.listarLivros();
        if (livros.isEmpty()) {
            System.out.println("📚 Nenhum livro cadastrado.");
        } else {
            livros.forEach(System.out::println);
        }
    }

    private void listarTodosAutores() {
        List<String> autores = autorService.listarAutores();
        if (autores.isEmpty()) {
            System.out.println("👤 Nenhum autor cadastrado.");
        } else {
            autores.forEach(System.out::println);
        }
    }

    private void listarAutoresPorAno() {
        int ano = lerInteiro("Digite o ano que deseja buscar: ");
        List<String> autoresVivos = autorService.listarAutoresVivosEmUmDeterminadoAno(ano);

        if (autoresVivos.isEmpty()) {
            System.out.println("❌ Nenhum autor vivo encontrado nesse ano.");
        } else {
            autoresVivos.forEach(System.out::println);
        }
    }

    private void listarLivrosPorIdioma() {
        System.out.println("Idiomas disponíveis:");
        for (Idiomas idioma : Idiomas.values()) {
            System.out.println("- " + idioma.getIdioma());
        }

        System.out.print("Digite o idioma desejado: ");
        String entrada = leitura.nextLine().trim();

        Idiomas idiomaEscolhido = Idiomas.fromString(entrada);
        if (idiomaEscolhido == null) {
            System.out.println("❌ \"" + entrada + "\" não é um idioma disponível.");
            return;
        }

        List<String> livros = livroService.listarLivrosPorIdioma(idiomaEscolhido.name());
        if (livros.isEmpty()) {
            System.out.println("❌ Nenhum livro encontrado nesse idioma.");
        } else {
            livros.forEach(System.out::println);
        }
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                int valor = Integer.parseInt(leitura.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Entrada inválida. Digite um número inteiro.");
            }
        }
    }
}
