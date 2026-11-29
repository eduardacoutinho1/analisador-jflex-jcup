import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/*
 * Programa principal. Encadeia as tres fases:
 *
 *   codigo-fonte -> Scanner (JFlex) -> tokens -> Parser (JCup) -> arvore
 *                -> Semantico -> tabela de simbolos
 *
 * Uso:  java -cp ".;java-cup-11b-runtime.jar" Main arquivo.txt
 */
public class Main {

    private static final String M = "        ";   // margem da saida

    // O construtor Parser(Scanner) e o que o JCup gera para ligar o parser
    // ao scanner; ele e marcado como obsoleto na biblioteca, dai a anotacao.
    @SuppressWarnings("deprecation")
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("Uso: java Main <arquivo>");
            return;
        }

        System.out.println("ANALISADOR LEXICO, SINTATICO E SEMANTICO");
        System.out.println();
        System.out.println("Codigo-fonte: " + args[0]);
        System.out.println();
        List<String> linhas = Files.readAllLines(Paths.get(args[0]), StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            System.out.printf("%s%3d | %s%n", M, i + 1, linhas.get(i));
        }

        /* ---------- Fase 1: lexico + sintatico ---------- */
        System.out.println();
        System.out.println("FASE 1  Analise lexica e sintatica");
        System.out.println(M + "(Scanner gerado pelo JFlex + Parser gerado pelo JCup)");
        System.out.println();

        Scanner scanner = new Scanner(
            new InputStreamReader(new FileInputStream(args[0]), StandardCharsets.UTF_8));
        Parser parser = new Parser(scanner);

        No raiz = null;
        java_cup.runtime.Symbol resultado = parser.parse();
        if (!parser.irrecuperavel && resultado != null) {
            raiz = (No) resultado.value;
        }

        if (raiz == null) {
            System.out.println(M + "Arvore sintatica: nao foi possivel construir");
            System.out.println(M + "(erro sintatico sem recuperacao; a analise foi interrompida)");
        } else {
            System.out.println(M + "Arvore sintatica:");
            System.out.println();
            raiz.imprimir(M);
        }

        /* ---------- Fase 2: semantico ---------- */
        System.out.println();
        System.out.println("FASE 2  Analise semantica");
        System.out.println();

        if (raiz == null) {
            System.out.println(M + "nao executada (nao ha arvore sintatica)");
        } else {
            TabelaSimbolos tabela = new Semantico().analisar(raiz);
            System.out.println(M + "Tabela de simbolos:");
            System.out.println();
            tabela.imprimir(M);
        }

        /* ---------- Fase 3: erros e veredito ---------- */
        System.out.println();
        System.out.println("FASE 3  Erros encontrados");
        System.out.println();
        Erros.imprimir(M);
        System.out.println();
        System.out.printf("%slexicos: %d   sintaticos: %d   semanticos: %d%n", M,
                          Erros.total(Erros.LEXICO), Erros.total(Erros.SINTATICO),
                          Erros.total(Erros.SEMANTICO));

        System.out.println();
        System.out.println(Erros.total() == 0 ? "RESULTADO: PROGRAMA ACEITO"
                                              : "RESULTADO: PROGRAMA REJEITADO");
    }
}
