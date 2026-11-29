# Analisador léxico, sintático e semântico (JFlex + JCup)

Trabalho 3 da disciplina Aspectos Teóricos da Computação (UNIFOR), Prof. Ronaldo Gonçalves.

Autora: Maria Eduarda Coutinho Angelim

O programa analisa um código-fonte escrito em uma mini linguagem de sintaxe parecida com C e executa três fases:

```
código-fonte -> Scanner (AFD gerado pelo JFlex)              -> tokens
             -> Parser (autômato com pilha gerado pelo JCup) -> árvore sintática
             -> Semantico (percorre a árvore)                -> tabela de símbolos
```

Ao final são exibidos a árvore sintática, a tabela de símbolos e os erros léxicos, sintáticos e semânticos, cada um com linha e coluna.

## A linguagem

- variáveis dos tipos `int`, `float` e `bool`
- expressões aritméticas (`+ - * /`), relacionais (`== != < > <= >=`) e lógicas (`&& || !`)
- `if / else`, `while`, `print` e blocos `{ }` com escopo próprio
- comentários de linha com `//`

```
int x = 10;
float media = 2.5;
bool ativo = true;

while (x > 0 && ativo) {
    if (x / 2 == 0) {
        x = x - 1;
    } else {
        x = x - 2;
    }
}
media = media * x + 1;
print(media);
```

## Como executar

Requisito: JDK instalado (`java` e `javac` no PATH). Os geradores JFlex e JCup já estão no repositório.

Windows:

```
run.bat valido1.txt
```

Linux ou Mac:

```
./run.sh valido1.txt
```

O código executa quatro passos:

1. o JFlex lê `Lexico.flex` e gera `Scanner.java`
2. o JCup lê `Sintatico.cup` e gera `Parser.java` e `sym.java`
3. o `javac` compila tudo
4. o programa `Main` analisa o arquivo informado

Depois de gerado e compilado, basta (Windows):

```
java -cp ".;java-cup-11b-runtime.jar" Main erro_misto.txt
```

No Linux e no Mac, troque o `;` do classpath por `:`.

## Arquivos de teste

| Arquivo | O que exercita | Resultado |
|---|---|---|
| `valido1.txt` | declarações, while, if/else e expressões | aceito |
| `valido2.txt` | escopos aninhados | aceito |
| `erro_lexico.txt` | símbolos fora do alfabeto | rejeitado |
| `erro_sintatico1.txt` | erros sintáticos com recuperação | rejeitado |
| `erro_sintatico2.txt` | erro sintático sem recuperação | rejeitado |
| `erro_semantico1.txt` | declaração e escopo | rejeitado |
| `erro_semantico2.txt` | tipos | rejeitado |
| `erro_misto.txt` | um erro de cada fase no mesmo arquivo | rejeitado |

## Regras semânticas

1. Toda variável deve ser declarada antes de ser usada.
2. Uma variável não pode ser declarada duas vezes no mesmo escopo.
3. Uma variável só existe dentro do bloco em que foi declarada.
4. O valor atribuído deve ter tipo compatível com o da variável (a única conversão aceita é de `int` para `float`).
5. Os operandos devem ter o tipo exigido pelo operador.
6. A condição de `if` e de `while` deve ser do tipo `bool`.

## Estrutura

| Arquivo | Função |
|---|---|
| `Lexico.flex` | especificação léxica (entrada do JFlex) |
| `Sintatico.cup` | gramática e ações (entrada do JCup) |
| `Token.java` | token com lexema, linha e coluna |
| `No.java` | nó da árvore sintática |
| `TabelaSimbolos.java` | tabela de símbolos com pilha de escopos |
| `Semantico.java` | verificações semânticas |
| `Erros.java` | coletor dos erros das três fases |
| `Main.java` | programa principal |
| `run.bat`, `run.sh` | geram, compilam e executam |

`Scanner.java`, `Parser.java`, `sym.java` e os `.class` são gerados pelo script e por isso não estão no repositório.
