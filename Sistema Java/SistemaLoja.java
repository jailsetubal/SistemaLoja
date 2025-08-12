import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Scanner;

class Produto {
    int id;
    String nome;
    double preco;
    int quantidade;
    String imagem; // Caminho final da imagem armazenada

    public Produto(int id, String nome, double preco, int quantidade, String imagem) {
        this.id = id;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
        this.imagem = imagem;
    }
}

public class SistemaLoja {
    static ArrayList<Produto> produtos = new ArrayList<>();
    static int proximoId = 1;
    static Scanner scanner = new Scanner(System.in);
    static final String PASTA_IMAGENS = "imagens";

    public static void main(String[] args) {
        int opcao;
        do {
            mostrarMenu();
            opcao = lerInteiro("Escolha uma opção: ");
            switch (opcao) {
                case 1: cadastrarProduto(); break;
                case 2: editarProduto(); break;
                case 3: excluirProduto(); break;
                case 4: listarProdutos(); break;
                case 5: venderProduto(); break;
                case 0: System.out.println("Saindo..."); break;
                default: System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    static void mostrarMenu() {
        System.out.println("\n=== MENU ===");
        System.out.println("1 - Cadastrar produto");
        System.out.println("2 - Editar produto");
        System.out.println("3 - Excluir produto");
        System.out.println("4 - Listar produtos");
        System.out.println("5 - Vender produto");
        System.out.println("0 - Sair");
    }

    static void cadastrarProduto() {
        System.out.println("\n=== CADASTRAR PRODUTO ===");
        String nome = lerTexto("Nome: ");
        double preco = lerDouble("Preço: ");
        int quantidade = lerInteiro("Quantidade: ");

        String caminhoImagem = lerTexto("Caminho da imagem: ");
        String caminhoFinal = salvarImagem(caminhoImagem);

        if (caminhoFinal != null) {
            produtos.add(new Produto(proximoId++, nome, preco, quantidade, caminhoFinal));
            System.out.println("Produto cadastrado com sucesso!");
        } else {
            System.out.println("Cadastro cancelado por erro na imagem.");
        }
    }

    static void editarProduto() {
        System.out.println("\n=== EDITAR PRODUTO ===");
        int id = lerInteiro("Digite o ID do produto: ");
        Produto p = buscarProdutoPorId(id);
        if (p != null) {
            p.nome = lerTexto("Novo nome: ");
            p.preco = lerDouble("Novo preço: ");
            p.quantidade = lerInteiro("Nova quantidade: ");
            
            String alterarImagem = lerTexto("Deseja alterar a imagem? (s/n): ");
            if (alterarImagem.equalsIgnoreCase("s")) {
                String caminhoImagem = lerTexto("Novo caminho da imagem: ");
                String caminhoFinal = salvarImagem(caminhoImagem);
                if (caminhoFinal != null) {
                    p.imagem = caminhoFinal;
                }
            }

            System.out.println("Produto atualizado!");
        } else {
            System.out.println("Produto não encontrado.");
        }
    }

    static void excluirProduto() {
        System.out.println("\n=== EXCLUIR PRODUTO ===");
        int id = lerInteiro("Digite o ID do produto: ");
        Produto p = buscarProdutoPorId(id);
        if (p != null) {
            produtos.remove(p);
            System.out.println("Produto excluído.");
        } else {
            System.out.println("Produto não encontrado.");
        }
    }

    static void listarProdutos() {
        System.out.println("\n=== LISTA DE PRODUTOS ===");
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        for (Produto p : produtos) {
            System.out.println("ID: " + p.id +
                    " | Nome: " + p.nome +
                    " | Preço: R$" + p.preco +
                    " | Estoque: " + p.quantidade +
                    " | Imagem: " + p.imagem);
        }
    }

    static void venderProduto() {
        System.out.println("\n=== VENDER PRODUTO ===");
        int id = lerInteiro("Digite o ID do produto: ");
        Produto p = buscarProdutoPorId(id);
        if (p != null) {
            int qtd = lerInteiro("Quantidade para vender: ");
            if (qtd > 0 && qtd <= p.quantidade) {
                p.quantidade -= qtd;
                System.out.println("Venda realizada! Total: R$" + (p.preco * qtd));
            } else {
                System.out.println("Quantidade inválida ou estoque insuficiente.");
            }
        } else {
            System.out.println("Produto não encontrado.");
        }
    }

    static Produto buscarProdutoPorId(int id) {
        for (Produto p : produtos) {
            if (p.id == id) return p;
        }
        return null;
    }

    static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    static int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    static double lerDouble(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor numérico válido.");
            }
        }
    }

    static String salvarImagem(String caminhoOrigem) {
        try {
            File pasta = new File(PASTA_IMAGENS);
            if (!pasta.exists()) {
                pasta.mkdir();
            }

            File arquivoOrigem = new File(caminhoOrigem);
            if (!arquivoOrigem.exists()) {
                System.out.println("Arquivo de imagem não encontrado.");
                return null;
            }

            String novoCaminho = PASTA_IMAGENS + File.separator + arquivoOrigem.getName();
            Files.copy(arquivoOrigem.toPath(), new File(novoCaminho).toPath(), StandardCopyOption.REPLACE_EXISTING);

            return novoCaminho;
        } catch (IOException e) {
            System.out.println("Erro ao copiar a imagem: " + e.getMessage());
            return null;
        }
    }
}
