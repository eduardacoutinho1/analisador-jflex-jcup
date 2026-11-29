import java_cup.runtime.Symbol;

%%

%public
%class Scanner
%cup
%unicode
%line
%column

%{
  /* Cria o token que sera enviado ao analisador sintatico (Parser).
     O valor do simbolo e um objeto Token, com lexema, linha e coluna. */
  private Symbol token(int tipo) {
    Token t = new Token(yytext(), yyline + 1, yycolumn + 1);
    return new Symbol(tipo, t.linha, t.coluna, t);
  }

  private void erroLexico() {
    Erros.registrar(Erros.LEXICO, yyline + 1, yycolumn + 1,
                    "simbolo '" + yytext() + "' nao pertence ao alfabeto da linguagem");
  }
%}

digito     = [0-9]
letra      = [A-Za-z_]
num_int    = {digito} {digito}*
num_real   = {digito} {digito}* "." {digito} {digito}*
ident      = {letra} ({letra}|{digito})*
espaco     = [ \t\r\n]+
comentario = "//" [^\r\n]*

%%

{espaco}        { /* ignorado: nenhum token e enviado ao parser */ }
{comentario}    { /* ignorado */ }

"int"           { return token(sym.KW_INT); }
"float"         { return token(sym.KW_FLOAT); }
"bool"          { return token(sym.KW_BOOL); }
"if"            { return token(sym.KW_IF); }
"else"          { return token(sym.KW_ELSE); }
"while"         { return token(sym.KW_WHILE); }
"print"         { return token(sym.KW_PRINT); }
"true"          { return token(sym.KW_TRUE); }
"false"         { return token(sym.KW_FALSE); }

"("             { return token(sym.ABRE_PAR); }
")"             { return token(sym.FECHA_PAR); }
"{"             { return token(sym.ABRE_CHAVE); }
"}"             { return token(sym.FECHA_CHAVE); }
";"             { return token(sym.PONTO_VIRGULA); }

"=="            { return token(sym.OP_IGUAL); }
"!="            { return token(sym.OP_DIFERENTE); }
"<="            { return token(sym.OP_MENOR_IGUAL); }
">="            { return token(sym.OP_MAIOR_IGUAL); }
"<"             { return token(sym.OP_MENOR); }
">"             { return token(sym.OP_MAIOR); }
"&&"            { return token(sym.OP_E); }
"||"            { return token(sym.OP_OU); }
"!"             { return token(sym.OP_NAO); }

"="             { return token(sym.OP_ATRIB); }
"+"             { return token(sym.OP_SOMA); }
"-"             { return token(sym.OP_SUB); }
"*"             { return token(sym.OP_MULT); }
"/"             { return token(sym.OP_DIV); }

{num_real}      { return token(sym.NUM_REAL); }
{num_int}       { return token(sym.NUM_INT); }
{ident}         { return token(sym.IDENT); }

<<EOF>>         { return new Symbol(sym.EOF, yyline + 1, yycolumn + 1); }

.               { erroLexico(); }
