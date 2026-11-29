/*
 * Analisador semantico. Percorre a arvore sintatica construida pelo Parser,
 * preenche a tabela de simbolos e aplica as regras semanticas:
 *
 *   1. toda variavel precisa ser declarada antes de ser usada;
 *   2. uma variavel nao pode ser declarada duas vezes no mesmo escopo;
 *   3. cada bloco { } abre um escopo, e a variavel so existe dentro dele;
 *   4. o valor atribuido precisa ter tipo compativel com o da variavel
 *      (a unica conversao aceita e de int para float);
 *   5. os operandos precisam ter o tipo exigido pelo operador;
 *   6. a condicao de if e de while precisa ser do tipo bool.
 */
public class Semantico {

    private static final String INT = "int";
    private static final String FLOAT = "float";
    private static final String BOOL = "bool";
    private static final String ERRO = "erro";   // expressao que ja gerou erro

    private final TabelaSimbolos tabela = new TabelaSimbolos();

    public TabelaSimbolos analisar(No raiz) {
        visitar(raiz);
        return tabela;
    }

    /* ---------------------------- comandos ---------------------------- */

    private void visitar(No n) {
        switch (n.tipo) {
            case "programa":
                for (No f : n.filhos) {
                    visitar(f);
                }
                break;

            case "bloco":
                tabela.abrirEscopo();
                for (No f : n.filhos) {
                    visitar(f);
                }
                tabela.fecharEscopo();
                break;

            case "declaracao":
                declaracao(n);
                break;

            case "atribuicao":
                atribuicao(n);
                break;

            case "if":
                condicao(n.filho(0), "if");
                visitar(n.filho(1));
                if (n.filhos.size() == 3) {
                    visitar(n.filho(2));
                }
                break;

            case "while":
                condicao(n.filho(0), "while");
                visitar(n.filho(1));
                break;

            case "print":
                tipoDe(n.filho(0));
                break;

            default:
                break;   // erro_sintatico: nada a verificar
        }
    }

    private void declaracao(No n) {
        String tipo = n.filho(0).valor;
        No id = n.filho(1);

        // O inicializador e analisado ANTES de a variavel entrar na tabela,
        // para que "int x = x + 1;" seja reportado como uso sem declaracao.
        String tipoExpr = (n.filhos.size() == 3) ? tipoDe(n.filho(2)) : null;

        TabelaSimbolos.Simbolo anterior = tabela.buscarNoEscopoAtual(id.valor);
        if (anterior != null) {
            erro(id, "variavel '" + id.valor + "' ja declarada neste escopo (linha "
                     + anterior.linha + ", coluna " + anterior.coluna + ")");
        } else {
            tabela.declarar(id.valor, tipo, id.linha, id.coluna);
        }

        if (tipoExpr != null && !compativel(tipo, tipoExpr)) {
            erro(n.filho(2), "tipos incompativeis: variavel '" + id.valor + "' e " + tipo
                             + ", mas a expressao e " + tipoExpr);
        }
    }

    private void atribuicao(No n) {
        No id = n.filho(0);
        String tipoExpr = tipoDe(n.filho(1));

        TabelaSimbolos.Simbolo s = tabela.buscar(id.valor);
        if (s == null) {
            erro(id, "variavel '" + id.valor + "' nao declarada");
            return;
        }
        s.usos++;
        if (!compativel(s.tipo, tipoExpr)) {
            erro(n.filho(1), "tipos incompativeis: variavel '" + id.valor + "' e " + s.tipo
                             + ", mas a expressao e " + tipoExpr);
        }
    }

    private void condicao(No expr, String comando) {
        String t = tipoDe(expr);
        if (!t.equals(BOOL) && !t.equals(ERRO)) {
            erro(expr, "a condicao do " + comando + " deve ser bool, mas a expressao e " + t);
        }
    }

    /* --------------------------- expressoes --------------------------- */

    /* Devolve o tipo da expressao, verificando os operandos pelo caminho. */
    private String tipoDe(No e) {
        switch (e.tipo) {
            case "int":   return INT;
            case "float": return FLOAT;
            case "bool":  return BOOL;

            case "id": {
                TabelaSimbolos.Simbolo s = tabela.buscar(e.valor);
                if (s == null) {
                    erro(e, "variavel '" + e.valor + "' nao declarada");
                    return ERRO;
                }
                s.usos++;
                return s.tipo;
            }

            case "op_unario": {
                String t = tipoDe(e.filho(0));
                if (t.equals(ERRO)) {
                    return ERRO;
                }
                if (e.valor.equals("-")) {
                    if (numerico(t)) {
                        return t;
                    }
                    erro(e, "operador '-' exige operando numerico, mas recebeu " + t);
                    return ERRO;
                }
                if (t.equals(BOOL)) {
                    return BOOL;
                }
                erro(e, "operador '!' exige operando bool, mas recebeu " + t);
                return ERRO;
            }

            default:
                return binario(e);
        }
    }

    private String binario(No e) {
        String a = tipoDe(e.filho(0));
        String b = tipoDe(e.filho(1));
        if (a.equals(ERRO) || b.equals(ERRO)) {
            return ERRO;   // o erro ja foi reportado; evita mensagens em cascata
        }

        switch (e.valor) {
            case "+": case "-": case "*": case "/":
                if (numerico(a) && numerico(b)) {
                    return (a.equals(FLOAT) || b.equals(FLOAT)) ? FLOAT : INT;
                }
                return erroDeOperandos(e, "numericos", a, b);

            case "<": case ">": case "<=": case ">=":
                if (numerico(a) && numerico(b)) {
                    return BOOL;
                }
                return erroDeOperandos(e, "numericos", a, b);

            case "==": case "!=":
                if ((numerico(a) && numerico(b)) || (a.equals(BOOL) && b.equals(BOOL))) {
                    return BOOL;
                }
                return erroDeOperandos(e, "de tipos compativeis", a, b);

            default:   // && e ||
                if (a.equals(BOOL) && b.equals(BOOL)) {
                    return BOOL;
                }
                return erroDeOperandos(e, "bool", a, b);
        }
    }

    /* ---------------------------- auxiliares --------------------------- */

    private boolean numerico(String t) {
        return t.equals(INT) || t.equals(FLOAT);
    }

    /* A variavel de tipo "destino" pode receber um valor de tipo "origem"? */
    private boolean compativel(String destino, String origem) {
        return origem.equals(ERRO)
            || destino.equals(origem)
            || (destino.equals(FLOAT) && origem.equals(INT));
    }

    private String erroDeOperandos(No e, String exigido, String a, String b) {
        erro(e, "operador '" + e.valor + "' exige operandos " + exigido
                + ", mas recebeu " + a + " e " + b);
        return ERRO;
    }

    private void erro(No n, String mensagem) {
        Erros.registrar(Erros.SEMANTICO, n.linha, n.coluna, mensagem);
    }
}
