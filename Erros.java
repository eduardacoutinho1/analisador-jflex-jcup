import java.util.ArrayList;
import java.util.List;

/*
 * Coletor de erros compartilhado pelas tres fases. Cada fase registra seus
 * erros aqui, sempre com linha e coluna, e o Main imprime tudo ao final.
 */
public class Erros {

    public static final String LEXICO = "LEXICO";
    public static final String SINTATICO = "SINTATICO";
    public static final String SEMANTICO = "SEMANTICO";

    private static class Erro {
        final String fase;
        final int linha;
        final int coluna;
        final String mensagem;

        Erro(String fase, int linha, int coluna, String mensagem) {
            this.fase = fase;
            this.linha = linha;
            this.coluna = coluna;
            this.mensagem = mensagem;
        }
    }

    private static final List<Erro> lista = new ArrayList<>();

    public static void registrar(String fase, int linha, int coluna, String mensagem) {
        lista.add(new Erro(fase, linha, coluna, mensagem));
    }

    public static int total() {
        return lista.size();
    }

    public static int total(String fase) {
        int n = 0;
        for (Erro e : lista) {
            if (e.fase.equals(fase)) {
                n++;
            }
        }
        return n;
    }

    /* Imprime os erros na ordem em que aparecem no codigo-fonte. */
    public static void imprimir(String margem) {
        if (lista.isEmpty()) {
            System.out.println(margem + "nenhum erro encontrado");
            return;
        }
        List<Erro> ordenada = new ArrayList<>(lista);
        ordenada.sort((a, b) -> a.linha != b.linha ? a.linha - b.linha : a.coluna - b.coluna);
        for (Erro e : ordenada) {
            System.out.printf("%sERRO %-9s  linha %d, coluna %d: %s%n",
                              margem, e.fase, e.linha, e.coluna, e.mensagem);
        }
    }
}
