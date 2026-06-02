import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class EntradaMFT {

    private String nome;
    private String caminho;
    private TipoEntrada tipo;
    private Map<String, String> fluxosDeDados; 
    private LocalDateTime criadoEm;
    private LocalDateTime modificadoEm;
    private boolean deletado;

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public EntradaMFT(String nome, String caminho, TipoEntrada tipo) {
        this.nome = nome;
        this.caminho = caminho;
        this.tipo = tipo;
        this.fluxosDeDados = new HashMap<>();
        this.criadoEm = LocalDateTime.now();
        this.modificadoEm = LocalDateTime.now();
        this.deletado = false;

        if (tipo == TipoEntrada.ARQUIVO) {
            fluxosDeDados.put("$DADOS", "");
        }
    }

    public void escrever(String conteudo) {
        fluxosDeDados.put("$DADOS", conteudo);
        this.modificadoEm = LocalDateTime.now();
    }

    public void escreverFluxo(String nomeFluxo, String conteudo) {
        fluxosDeDados.put(nomeFluxo, conteudo);
        this.modificadoEm = LocalDateTime.now();
    }

    public String ler() {
        return fluxosDeDados.getOrDefault("$DADOS", "");
    }

    public String lerFluxo(String nomeFluxo) {
        return fluxosDeDados.getOrDefault(nomeFluxo, null);
    }

    public void renomear(String novoNome) {
        this.nome = novoNome;
        this.modificadoEm = LocalDateTime.now();
    }

    public void marcarDeletado() {
        this.deletado = true;
    }

    public String getNome() { 
        return nome; 
    }
    
    public String getCaminho() { 
        return caminho; 
    }

    public void setCaminho(String caminho) { this.caminho = caminho; }

    public TipoEntrada getTipo() { 
        return tipo; 
    }

    public boolean isDeletado() { 
        return deletado; 
    }

    public long getTamanho() {
        String dados = fluxosDeDados.get("$DADOS");
        return dados != null ? dados.length() : 0;
    }

    @Override
    public String toString() {
        String icone = tipo == TipoEntrada.DIRETORIO ? "[DIR]" : "[ARQ]";
        return String.format("%s %-35s | %5d bytes | modificado: %s",
                icone, caminho, getTamanho(), modificadoEm.format(FORMATO));
    }
}