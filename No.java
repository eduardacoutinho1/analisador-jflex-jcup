import java.util.ArrayList;
import java.util.List;

/*
 * No da arvore sintatica. E criado pelas acoes do arquivo Sintatico.cup a
 * cada reducao de uma producao da gramatica.
 *
 *   tipo   = o que o no representa (programa, declaracao, if, op_binario...)
 *   valor  = informacao extra, quando existe (nome do identificador, o
 *            operador, o numero)
 *   linha, coluna = posicao no codigo-fonte, usada nas mensagens de erro
 */
public class No {

    public final String tipo;
    public final String valor;
    public final int linha;
    public final int coluna;
    public final List<No> filhos = new ArrayList<>();

    public No(String tipo, String valor, int linha, int coluna, No... filhos) {
        this.tipo = tipo;
        this.valor = valor;
        this.linha = linha;
        this.coluna = coluna;
        for (No f : filhos) {
            this.filhos.add(f);
        }
    }

    /* Cria um no a partir de um token (folhas e operadores). */
    public No(String tipo, Token t, No... filhos) {
        this(tipo, t.lexema, t.linha, t.coluna, filhos);
    }

    public No filho(int i) {
        return filhos.get(i);
    }

    private String rotulo() {
        return valor == null ? tipo : tipo + ": " + valor;
    }

    /* Imprime a arvore com um no por linha, indentando os filhos. */
    public void imprimir(String margem) {
        System.out.println(margem + rotulo());
        imprimirFilhos(margem);
    }

    private void imprimirFilhos(String prefixo) {
        for (int i = 0; i < filhos.size(); i++) {
            boolean ultimo = (i == filhos.size() - 1);
            No f = filhos.get(i);
            System.out.println(prefixo + (ultimo ? "`-- " : "|-- ") + f.rotulo());
            f.imprimirFilhos(prefixo + (ultimo ? "    " : "|   "));
        }
    }
}
