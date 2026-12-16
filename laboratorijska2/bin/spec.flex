%%

%class MPLexer
%function next_token
%line
%column
%debug
%type Yytoken

%eofval{
return new Yytoken( sym.EOF, null, yyline, yycolumn);
%eofval}

%{
KWTable kwTable = new KWTable();
Yytoken getKW()
{
	return new Yytoken( kwTable.find( yytext() ),
	yytext(), yyline, yycolumn );
}
%}

%xstate KOMENTAR

slovo = [a-zA-Z]
cifra = [0-9]
cifra8 = [0-7]
cifra16 = [0-9a-fA-F]

%%

"%%" { yybegin( KOMENTAR ); }
<KOMENTAR>~"%%" { yybegin( YYINITIAL ); }
<KOMENTAR>[^] { ; }

[\t\n\r ] { ; }
\( { return new Yytoken( sym.LEFTPAR, yytext(), yyline, yycolumn ); }
\) { return new Yytoken( sym.RIGHTPAR, yytext(), yyline, yycolumn ); }
\{ { return new Yytoken( sym.LEFTBRACE, yytext(), yyline, yycolumn ); }
\} { return new Yytoken( sym.RIGHTBRACE, yytext(), yyline, yycolumn ); }

\+ { return new Yytoken( sym.PLUS, yytext(), yyline, yycolumn ); }
\- { return new Yytoken( sym.MINUS, yytext(), yyline, yycolumn ); }
= { return new Yytoken( sym.ASSIGN, yytext(), yyline, yycolumn ); }

; { return new Yytoken( sym.SEMICOLON, yytext(), yyline, yycolumn ); }
: { return new Yytoken( sym.COLON, yytext(), yyline, yycolumn ); }
, { return new Yytoken( sym.COMMA, yytext(), yyline, yycolumn ); }

({slovo}|_)({slovo}|{cifra}|_)* { return getKW(); }

0oct{cifra8}+ { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }
0hex{cifra16}+ { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }
(0dec)?{cifra}+ { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }

{cifra}+\.{cifra}*(E[+\-]?{cifra}+)? { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }

'[^\n\r]' { return new Yytoken( sym.CONST, yytext(), yyline, yycolumn ); }

. { if (yytext() != null && yytext().length() > 0) System.out.println( "ERROR: " + yytext() + " line: " + (yyline+1) + " column: " + (yycolumn+1) ); }