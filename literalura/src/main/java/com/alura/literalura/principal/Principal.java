package com.alura.literalura.principal;

import com.alura.literalura.model.*;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LivroRepository;
import com.alura.literalura.service.ConsumoAPI;
import com.alura.literalura.service.ConverteDados;


import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private final String URL_BASE = "https://gutendex.com/books/?search=";
    private ConverteDados conversor = new ConverteDados();
    private LivroRepository repositoryLivro;
    private AutorRepository repositoryAutor;
    private List<Autor> autores;
    private List<Livro> livros;

    public Principal(LivroRepository repositoryLivro, AutorRepository repositoryAutor) {
        this.repositoryLivro = repositoryLivro;
        this.repositoryAutor = repositoryAutor;
    }

    public void exibeMenu() {
        var opcao = -1;
        while (opcao != 0) {
            System.out.println("*********************************\n");
            var menu = """
                    1 - Buscar livros por título
                    2 - Mostrar livros registrados
                    3 - Mostrar autores registrados
                    4 - Autores vivos em determinado ano
                    5 - Buscar livros por idioma
                    6 - Top 10 livros mais baixados
                    7 - Livro mais baixado e o menos baixado 
                    
                    0 - Sair
                    
                    """;


            System.out.println(menu);
            while (!teclado.hasNextInt()) {
                System.out.println("Formato inválido, insira um número do menu!");
                teclado.nextLine();
            }
            opcao = teclado.nextInt();
            teclado.nextLine();
            switch (opcao) {
                case 1:
                    buscarLivro();
                    break;
                case 2:
                    mostrarLivros();
                    break;
                case 3:
                    mostrarAutores();
                    break;
                case 4:
                    autoresVivosPorAno();
                    break;
                case 5:
                    buscarLivroPorIdioma();
                    break;
                case 6:
                    top10LivrosMaisBaixados();
                    break;
                case 7:
                    rankingLivro();
                    break;
                case 0:
                    System.out.println("Encerrando aplicação");
                    break;
                default:
                    System.out.printf("Opção inválida\n");
            }
        }
    }

    private DadosBusca getBusca() {
        System.out.println("Escreva o nome do livro: ");
        var nomeLivro = teclado.nextLine();
        var json = consumoApi.obterDados(URL_BASE + nomeLivro.replace(" ", "%20"));
        DadosBusca datos = conversor.obterDados(json, DadosBusca.class);
        return datos;

    }

    private void buscarLivro() {
        DadosBusca dadosBusca = getBusca();
        if (dadosBusca != null && !dadosBusca.resultado().isEmpty()) {
            DadosLivros primerLibro = dadosBusca.resultado().get(0);


            Livro livro = new Livro(primerLibro);
            System.out.println("***** Livro *****");
            System.out.println(livro);
            System.out.println("*****************");

                Optional<Livro> livroExiste = repositoryLivro.findByTitulo(livro.getTitulo());
                if (livroExiste.isPresent()){
                    System.out.println("\nO livro ja está registrado\n");
                }else {

                    if (!primerLibro.autor().isEmpty()) {
                        DadosAutor autor = primerLibro.autor().get(0);
                        Autor autor1 = new Autor(autor);
                        Optional<Autor> autorOptional = repositoryAutor.findByNome(autor1.getNome());

                        if (autorOptional.isPresent()) {
                            Autor autorExiste = autorOptional.get();
                            livro.setAutor(autorExiste);
                            repositoryLivro.save(livro);
                        } else {
                            Autor autorNuevo = repositoryAutor.save(autor1);
                            livro.setAutor(autorNuevo);
                            repositoryLivro.save(livro);
                        }

                        Integer numeroDescargas = livro.getNumero_downloads() != null ? livro.getNumero_downloads() : 0;
                        System.out.println("********** Libro **********");
                        System.out.printf("Titulo: %s%nAutor: %s%nIdioma: %s%nNumero de Descargas: %s%n",
                                livro.getTitulo(), autor1.getNome(), livro.getIdioma(), livro.getNumero_downloads());
                        System.out.println("***************************\n");
                    } else {
                        System.out.println("Sin autor");
                    }
                }
        } else {
            System.out.println("libro no encontrado");
        }
    }
    private void mostrarLivros() {
        livros = repositoryLivro.findAll();
        livros.stream()
                .forEach(System.out::println);
    }

    private void mostrarAutores() {
        autores = repositoryAutor.findAll();
        autores.stream()
                .forEach(System.out::println);
    }

    private void autoresVivosPorAno() {
        System.out.println("Insira o ano do autor: ");
        var ano = teclado.nextInt();
        autores = repositoryAutor.listaAutoresVivosPorAno(ano);
        autores.stream()
                .forEach(System.out::println);
    }

    private List<Livro> datosBusquedaLenguaje(String idioma){
        var dado = Idioma.fromString(idioma);
        System.out.println("Idioma buscado: " + dado);

        List<Livro> livroPorIdioma = repositoryLivro.findByIdioma(dado);
        return livroPorIdioma;
    }

    private void buscarLivroPorIdioma(){
        System.out.println("Selecione o idioma: ");

        var opcao = -1;
        while (opcao != 0) {
            var opciones = """
                    1. en - Inglês
                    2. es - Espanhol
                    3. fr - Francês
                    4. pt - Português
                    
                    0. Voltar
                    """;
            System.out.println(opciones);
            while (!teclado.hasNextInt()) {
                System.out.println("Formato inválido, insira um número valido");
                teclado.nextLine();
            }
            opcao = teclado.nextInt();
            teclado.nextLine();
            switch (opcao) {
                case 1:
                    List<Livro> livrosIngles = datosBusquedaLenguaje("[en]");
                    livrosIngles.forEach(System.out::println);
                    break;
                case 2:
                    List<Livro> livrosEspanhol = datosBusquedaLenguaje("[es]");
                    livrosEspanhol.forEach(System.out::println);
                    break;
                case 3:
                    List<Livro> livrosFrances = datosBusquedaLenguaje("[fr]");
                    livrosFrances.forEach(System.out::println);
                    break;
                case 4:
                    List<Livro> livrosPortugues = datosBusquedaLenguaje("[pt]");
                    livrosPortugues.forEach(System.out::println);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Nenhum idioma selecionado");
            }
        }
    }

    private void top10LivrosMaisBaixados() {
        List<Livro> topLivros = repositoryLivro.top10LivrosMaisBaixados();
        topLivros.forEach(System.out::println);
    }

    private void rankingLivro() {
        livros = repositoryLivro.findAll();
        IntSummaryStatistics est = livros.stream()
                .filter(l -> l.getNumero_downloads() > 0)
                .collect(Collectors.summarizingInt(Livro::getNumero_downloads));

        Livro livroMaisBaixado = livros.stream()
                .filter(l -> l.getNumero_downloads() == est.getMax())
                .findFirst()
                .orElse(null);

        Livro livroMenosBaixado = livros.stream()
                .filter(l -> l.getNumero_downloads() == est.getMin())
                .findFirst()
                .orElse(null);
        System.out.println("******************************************************");
        System.out.printf("%nLivro mais baixado: %s%nNúmero de descargas: " +
                "%d%n%nLibro menos baixado: %s%nNúmero de descargas: " +
                "%d%n%n", livroMaisBaixado.getTitulo(),est.getMax(),
                livroMenosBaixado.getTitulo(),est.getMin());
        System.out.println("******************************************************");
    }

}






