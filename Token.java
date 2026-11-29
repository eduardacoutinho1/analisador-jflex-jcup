/*
 * Token entregue pelo analisador lexico ao analisador sintatico.
 * Guarda o lexema e a posicao (linha e coluna) em que ele aparece no
 * codigo-fonte, para que os erros possam ser reportados com posicao.
 */
public class Token {

    public final String lexema;
    public final int linha;
    public final int coluna;

    public Token(String lexema, int linha, int coluna) {
        this.lexema = lexema;
        this.linha = linha;
        this.coluna = coluna;
    }
}
