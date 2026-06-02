import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class Journal {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public record RegistroJournal(String operacao, String alvo, LocalDateTime momento) {
        @Override
        public String toString() {
            return String.format("[%s]  %-18s -> \"%s\"", momento.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), operacao, alvo);
        }
    }

    private final List<RegistroJournal> registros = new ArrayList<>();

    public void registrar(String operacao, String alvo) {
        registros.add(new RegistroJournal(operacao, alvo, LocalDateTime.now()));
    }

    public void exibirRegistros() {
        System.out.println("\nNTFS Journal ($UsnJrnl / $LogFile)");
        if (registros.isEmpty()) {
            System.out.println("(nenhuma operação registrada)");
        } else {
            registros.forEach(r -> System.out.println(r));
        }
        System.out.println();
    }
}