import java.util.Scanner;

public class Main {

    private static final SistemaArquivosNTFS sistemaArquivos = new SistemaArquivosNTFS();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Mini Sistema de Arquivos NTFS");
        System.out.println();

        boolean executando = true;
        while (executando) {
            exibirMenu();
            System.out.print("Opção: ");
            String opcao = scanner.nextLine().trim();
            System.out.println();

            switch (opcao) {
                case "1"  -> executarCriarArquivo();
                case "2"  -> executarCriarDiretorio();
                case "3"  -> executarEscrever();
                case "4"  -> executarAnexar();
                case "5"  -> executarLer();
                case "6"  -> executarRenomear();
                case "7"  -> executarMover();
                case "8"  -> executarDeletar();
                case "9"  -> sistemaArquivos.listarTudo();
                case "10" -> sistemaArquivos.exibirjournal();
                case "0"  -> executando = false;
                default   -> System.out.println("Opcao invalida. Tente novamente.\n");
            }
        }

        System.out.println("Sistema encerrado.");
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("1.  Criar arquivo");
        System.out.println("2.  Criar diretorio");
        System.out.println("3.  Escrever/sobrescrever conteudo");
        System.out.println("4.  Anexar ao conteudo existente");
        System.out.println("5.  Ler arquivo");
        System.out.println("6.  Renomear arquivo/diretorio");
        System.out.println("7.  Mover arquivo/diretorio");
        System.out.println("8.  Deletar arquivo/diretorio");
        System.out.println("9.  Listar MFT");
        System.out.println("10. Exibir Journal");
        System.out.println("0.  Sair");
    }

    private static void executarCriarArquivo() {
        System.out.print("Caminho do arquivo (ex: /documentos/texto.txt): ");
        String caminho = scanner.nextLine().trim();
        try {
            sistemaArquivos.criarArquivo(caminho);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarCriarDiretorio() {
        System.out.print("Caminho do diretorio (ex: /documentos): ");
        String caminho = scanner.nextLine().trim();
        try {
            sistemaArquivos.criarDiretorio(caminho);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarEscrever() {
        System.out.print("Caminho do arquivo: ");
        String caminho = scanner.nextLine().trim();
        System.out.print("Conteudo: ");
        String conteudo = scanner.nextLine();
        try {
            sistemaArquivos.escrever(caminho, conteudo);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarAnexar() {
        System.out.print("Caminho do arquivo: ");
        String caminho = scanner.nextLine().trim();
        System.out.print("Conteudo a anexar: ");
        String conteudo = scanner.nextLine();
        try {
            sistemaArquivos.anexar(caminho, conteudo);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarLer() {
        System.out.print("Caminho do arquivo: ");
        String caminho = scanner.nextLine().trim();
        try {
            sistemaArquivos.ler(caminho);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarRenomear() {
        System.out.print("Caminho atual: ");
        String caminho = scanner.nextLine().trim();
        System.out.print("Novo nome: ");
        String novoNome = scanner.nextLine().trim();
        try {
            sistemaArquivos.renomear(caminho, novoNome);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarMover() {
        System.out.print("Caminho de origem: ");
        String origem = scanner.nextLine().trim();
        System.out.print("Diretorio de destino (ex: /backup): ");
        String destino = scanner.nextLine().trim();
        try {
            sistemaArquivos.mover(origem, destino);
        } catch (RuntimeException e) {
            System.out.println("Erro: " + e.getMessage());
        }
        System.out.println();
    }

    private static void executarDeletar() {
        System.out.print("Caminho a deletar: ");
        String caminho = scanner.nextLine().trim();
        System.out.print("Confirmar delecao de \"" + caminho + "\"? (s/n): ");
        String confirmacao = scanner.nextLine().trim().toLowerCase();
        if (confirmacao.equals("s")) {
            try {
                sistemaArquivos.deletar(caminho);
            } catch (RuntimeException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } else {
            System.out.println("Operacao cancelada.");
        }
        System.out.println();
    }
}