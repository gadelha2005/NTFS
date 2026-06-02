import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class SistemaArquivosNTFS {

    private final Map<String, EntradaMFT> tabelaMFT = new LinkedHashMap<>();
    private final Journal journal = new Journal();

    public SistemaArquivosNTFS() {
        EntradaMFT raiz = new EntradaMFT("raiz", "/", TipoEntrada.DIRETORIO);
        tabelaMFT.put("/", raiz);
        journal.registrar("FORMATAR", "/");
    }

    public void criarArquivo(String caminho) {
        verificarNaoExiste(caminho);
        String nome = extrairNome(caminho);
        tabelaMFT.put(caminho, new EntradaMFT(nome, caminho, TipoEntrada.ARQUIVO));
        try {
            Files.createFile(Path.of(caminho));
        } catch (IOException e) {
            throw new RuntimeException("Falha ao criar arquivo no disco: " + caminho, e);
        }
        journal.registrar("CRIAR_ARQUIVO", caminho);
        System.out.println("Arquivo criado: " + caminho);
    }

    public void criarDiretorio(String caminho) {
        verificarNaoExiste(caminho);
        String nome = extrairNome(caminho);
        tabelaMFT.put(caminho, new EntradaMFT(nome, caminho, TipoEntrada.DIRETORIO));
        try {
            Files.createDirectories(Path.of(caminho));
        } catch (IOException e) {
            throw new RuntimeException("Falha ao criar diretório no disco: " + caminho, e);
        }
        journal.registrar("CRIAR_DIR", caminho);
        System.out.println("Diretório criado: " + caminho);
    }


    public void escrever(String caminho, String conteudo) {
        EntradaMFT entrada = obterEntrada(caminho);
        entrada.escrever(conteudo);
        try {
            Files.writeString(Path.of(caminho), conteudo);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao escrever no disco: " + caminho, e);
        }
        journal.registrar("ESCREVER", caminho);
        System.out.println("Conteúdo escrito em: " + caminho);
    }

    public void anexar(String caminho, String conteudo) {
        EntradaMFT entrada = obterEntrada(caminho);
        String novoConteudo = entrada.ler() + conteudo;
        entrada.escrever(novoConteudo);
        try {
            Files.writeString(Path.of(caminho), novoConteudo);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao anexar no disco: " + caminho, e);
        }
        journal.registrar("ANEXAR", caminho);
        System.out.println("Conteúdo anexado em: " + caminho);
    }

    public void ler(String caminho) {
        EntradaMFT entrada = obterEntrada(caminho);
        System.out.println("  ── Conteúdo de \"" + caminho + "\" ──");
        String conteudo = entrada.ler();
        System.out.println(conteudo.isEmpty() ? "  (arquivo vazio)" : "  " + conteudo);
    }

    public void deletar(String caminho) {
        EntradaMFT entrada = obterEntrada(caminho);
        entrada.marcarDeletado();
        try {
            Files.delete(Path.of(caminho));
        } catch (IOException e) {
            throw new RuntimeException("Falha ao deletar do disco: " + caminho, e);
        }
        journal.registrar("DELETAR", caminho);
        System.out.println(caminho + "\" marcado como deletado (soft delete NTFS).");
    }

    public void renomear(String caminho, String novoNome) {
        EntradaMFT entrada = obterEntrada(caminho);
        String novoCaminho = extrairPai(caminho) + "/" + novoNome;
        entrada.renomear(novoNome);
        entrada.setCaminho(novoCaminho);
        tabelaMFT.remove(caminho);
        tabelaMFT.put(novoCaminho, entrada);
        try {
            Files.move(Path.of(caminho), Path.of(novoCaminho));
        } catch (IOException e) {
            throw new RuntimeException("Falha ao renomear no disco: " + caminho + " -> " + novoCaminho, e);
        }
        journal.registrar("RENOMEAR", caminho + " → " + novoCaminho);
        System.out.println("Renomeado para: " + novoCaminho);
    }

    public void mover(String caminhoOrigem, String diretorioDestino) {
        EntradaMFT entrada = obterEntrada(caminhoOrigem);
        String novoCaminho = diretorioDestino + "/" + entrada.getNome();
        entrada.setCaminho(novoCaminho);
        tabelaMFT.remove(caminhoOrigem);
        tabelaMFT.put(novoCaminho, entrada);
        try {
            Files.move(Path.of(caminhoOrigem), Path.of(novoCaminho));
        } catch (IOException e) {
            throw new RuntimeException("Falha ao mover no disco: " + caminhoOrigem + " -> " + novoCaminho, e);
        }
        journal.registrar("MOVER", caminhoOrigem + " → " + novoCaminho);
        System.out.println("Movido para: " + novoCaminho);
    }

    public void listarTudo() {
        System.out.println("Master File Table (MFT)");
        boolean vazio = true;
        for (EntradaMFT entrada : tabelaMFT.values()) {
            if (!entrada.isDeletado()) {
                System.out.println("  " + entrada);
                vazio = false;
            }
        }
        if (vazio) System.out.println("  (MFT vazia)");
        System.out.println();
    }

    public void exibirjournal() {
        journal.exibirRegistros();
    }

    private EntradaMFT obterEntrada(String caminho) {
        EntradaMFT entrada = tabelaMFT.get(caminho);
        if (entrada == null || entrada.isDeletado()) {
            throw new RuntimeException("Entrada não encontrada ou deletada: " + caminho);
        }
        return entrada;
    }

    private void verificarNaoExiste(String caminho) {
        EntradaMFT entrada = tabelaMFT.get(caminho);
        if (entrada != null && !entrada.isDeletado()) {
            throw new RuntimeException("Já existe uma entrada em: " + caminho);
        }
    }

    private String extrairNome(String caminho) {
        String[] partes = caminho.split("/");
        return partes[partes.length - 1];
    }

    private String extrairPai(String caminho) {
        int ultimo = caminho.lastIndexOf("/");
        return ultimo <= 0 ? "/" : caminho.substring(0, ultimo);
    }
}