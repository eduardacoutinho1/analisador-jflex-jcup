import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Tabela de simbolos com controle de escopo.
 *
 * Os escopos ativos ficam em uma PILHA: o escopo global esta na base e cada
 * bloco { } aberto empilha um novo escopo, que e desempilhado quando o bloco
 * fecha. A busca por um nome comeca no topo (escopo mais interno) e desce
 * ate o global, de modo que um bloco enxerga as variaveis de fora, mas as
 * variaveis dele deixam de existir quando ele termina.
 */
public class TabelaSimbolos {

    public static class Simbolo {
        public final String nome;
        public final String tipo;
        public final String escopo;
        public final int nivel;
        public final int linha;
        public final int coluna;
        public int usos = 0;

        Simbolo(String nome, String tipo, String escopo, int nivel, int linha, int coluna) {
            this.nome = nome;
            this.tipo = tipo;
            this.escopo = escopo;
            this.nivel = nivel;
            this.linha = linha;
            this.coluna = coluna;
        }
    }

    /* Pilha de escopos ativos (o ultimo elemento e o topo). */
    private final List<Map<String, Simbolo>> pilha = new ArrayList<>();
    private final List<String> nomesDosEscopos = new ArrayList<>();

    /* Todos os simbolos ja declarados, inclusive os de escopos ja fechados. */
    private final List<Simbolo> todos = new ArrayList<>();

    private int contadorDeBlocos = 0;

    public TabelaSimbolos() {
        pilha.add(new HashMap<>());
        nomesDosEscopos.add("global");
    }

    public void abrirEscopo() {
        contadorDeBlocos++;
        pilha.add(new HashMap<>());
        nomesDosEscopos.add("bloco " + contadorDeBlocos);
    }

    public void fecharEscopo() {
        pilha.remove(pilha.size() - 1);
        nomesDosEscopos.remove(nomesDosEscopos.size() - 1);
    }

    /* Procura apenas no escopo do topo: usado para detectar redeclaracao. */
    public Simbolo buscarNoEscopoAtual(String nome) {
        return pilha.get(pilha.size() - 1).get(nome);
    }

    /* Procura do escopo mais interno ate o global. */
    public Simbolo buscar(String nome) {
        for (int i = pilha.size() - 1; i >= 0; i--) {
            Simbolo s = pilha.get(i).get(nome);
            if (s != null) {
                return s;
            }
        }
        return null;
    }

    public Simbolo declarar(String nome, String tipo, int linha, int coluna) {
        int nivel = pilha.size() - 1;
        Simbolo s = new Simbolo(nome, tipo, nomesDosEscopos.get(nivel), nivel, linha, coluna);
        pilha.get(nivel).put(nome, s);
        todos.add(s);
        return s;
    }

    public void imprimir(String margem) {
        if (todos.isEmpty()) {
            System.out.println(margem + "(vazia: nenhuma variavel declarada)");
            return;
        }
        System.out.printf("%s%-3s %-12s %-7s %-10s %-6s %-6s %-7s %s%n",
                          margem, "#", "nome", "tipo", "escopo", "nivel", "linha", "coluna", "usos");
        System.out.println(margem + "---------------------------------------------------------------");
        int i = 1;
        for (Simbolo s : todos) {
            System.out.printf("%s%-3d %-12s %-7s %-10s %-6d %-6d %-7d %d%n",
                              margem, i++, s.nome, s.tipo, s.escopo, s.nivel, s.linha, s.coluna, s.usos);
        }
    }
}
