package br.com.dfcodelab.help;

import java.util.*;

public class HelpRegistry {

    private final Map<String, HelpEntry> byName = new LinkedHashMap<>();
    private final Map<String, List<HelpEntry>> byCategory = new LinkedHashMap<>();

    public void register(HelpEntry entry) {
        byName.put(entry.name().toLowerCase(), entry);
        byCategory.computeIfAbsent(entry.category(), k -> new ArrayList<>()).add(entry);
    }

    public HelpEntry get(String name) {
        return byName.get(name.toLowerCase());
    }

    public List<HelpEntry> getByCategory(String category) {
        return byCategory.getOrDefault(category, List.of());
    }

    public List<String> getCategories() {
        return new ArrayList<>(byCategory.keySet());
    }

    public List<HelpEntry> search(String term) {
        String lower = term.toLowerCase();
        return byName.values().stream()
                .filter(e -> e.name().toLowerCase().contains(lower) ||
                        e.description().toLowerCase().contains(lower))
                .toList();
    }

    public static HelpRegistry createDefault() {
        var reg = new HelpRegistry();

        reg.register(new HelpEntry("abs", "Funcoes Matematicas",
                "Retorna o valor absoluto de um numero.", "abs(x: real) : real",
                "var\n  x: inteiro\ninicio\n  x <- abs(-5)\n  escreval(x)  // Saida: 5",
                "Funciona com inteiros e reais.", "raiz, pot"));
        reg.register(new HelpEntry("raiz", "Funcoes Matematicas",
                "Calcula a raiz quadrada de um numero.", "raiz(x: real) : real",
                "var\n  x: real\ninicio\n  x <- raiz(25)\n  escreval(x)  // Saida: 5.0",
                "Para outras potencias, use pot(base, exp).", "pot, abs"));
        reg.register(new HelpEntry("pot", "Funcoes Matematicas",
                "Calcula a potenciacao (base elevado ao expoente).", "pot(base: real, exp: real) : real",
                "var\n  x: real\ninicio\n  x <- pot(2, 10)\n  escreval(x)  // Saida: 1024.0",
                "Use raiz() para raiz quadrada.", "raiz, abs"));
        reg.register(new HelpEntry("arred", "Funcoes Matematicas",
                "Arredonda um valor real para o inteiro mais proximo.", "arred(x: real) : inteiro",
                "var\n  x: inteiro\ninicio\n  x <- arred(3.7)\n  escreval(x)  // Saida: 4",
                "Para truncar (sem arredondar), use trunc().", "trunc"));
        reg.register(new HelpEntry("trunc", "Funcoes Matematicas",
                "Trunca um valor real, descartando a parte decimal.", "trunc(x: real) : inteiro",
                "var\n  x: inteiro\ninicio\n  x <- trunc(3.9)\n  escreval(x)  // Saida: 3",
                "Para arredondar, use arred().", "arred"));

        reg.register(new HelpEntry("compr", "Funcoes String",
                "Retorna o comprimento de uma cadeia de caracteres.", "compr(s: caractere) : inteiro",
                "var\n  n: inteiro\ninicio\n  n <- compr(\"Ola\")\n  escreval(n)  // Saida: 3",
                "", "copia, pos"));
        reg.register(new HelpEntry("copia", "Funcoes String",
                "Retorna uma subcadeia a partir de uma posicao e comprimento.", "copia(s: caractere, pos: inteiro, len: inteiro) : caractere",
                "var\n  s: caractere\ninicio\n  s <- copia(\"abcdef\", 2, 3)\n  escreval(s)  // Saida: bcd",
                "A posicao comeca em 1.", "compr, pos"));
        reg.register(new HelpEntry("pos", "Funcoes String",
                "Retorna a posicao de uma subcadeia dentro de uma cadeia.", "pos(sub: caractere, s: caractere) : inteiro",
                "var\n  p: inteiro\ninicio\n  p <- pos(\"cd\", \"abcdef\")\n  escreval(p)  // Saida: 3",
                "Retorna 0 se nao encontrar.", "compr, copia"));
        reg.register(new HelpEntry("maiusc", "Funcoes String",
                "Converte uma cadeia para maiusculas.", "maiusc(s: caractere) : caractere",
                "escreval(maiusc(\"ola\"))  // Saida: OLA",
                "", "minusc"));
        reg.register(new HelpEntry("minusc", "Funcoes String",
                "Converte uma cadeia para minusculas.", "minusc(s: caractere) : caractere",
                "escreval(minusc(\"OLA\"))  // Saida: ola",
                "", "maiusc"));

        reg.register(new HelpEntry("se", "Estruturas",
                "Executa bloco de comandos se a condicao for verdadeira.",
                "se <condicao> entao\n  <comandos>\nsenao\n  <comandos>\nfimse",
                "var\n  x: inteiro\ninicio\n  leia(x)\n  se x > 0 entao\n    escreval(\"Positivo\")\n  senao\n    escreval(\"Negativo ou zero\")\n  fimse",
                "O bloco senao e opcional.", "escolha"));
        reg.register(new HelpEntry("para", "Estruturas",
                "Laco de repeticao com contador.",
                "para <var> de <inicio> ate <fim> [passo <p>] faca\n  <comandos>\nfimpara",
                "var\n  i: inteiro\ninicio\n  para i de 1 ate 10 faca\n    escreval(i)\n  fimpara",
                "O passo padrao e 1.", "enquanto, repita"));
        reg.register(new HelpEntry("enquanto", "Estruturas",
                "Laco de repeticao com condicao no inicio.",
                "enquanto <condicao> faca\n  <comandos>\nfimenquanto",
                "var\n  i: inteiro\ninicio\n  i <- 1\n  enquanto i <= 10 faca\n    escreval(i)\n    i <- i + 1\n  fimenquanto",
                "O laco pode nao executar se a condicao for falsa.", "para, repita"));
        reg.register(new HelpEntry("repita", "Estruturas",
                "Laco de repeticao com condicao no final.",
                "repita\n  <comandos>\nate <condicao>",
                "var\n  n: inteiro\ninicio\n  repita\n    leia(n)\n  ate n = 0",
                "Executa pelo menos uma vez.", "para, enquanto"));

        reg.register(new HelpEntry("e", "Operadores",
                "Operador logico E (AND). Verdadeiro se ambos forem verdadeiros.",
                "<expr1> e <expr2>", "se (x > 0) e (x < 100) entao ...",
                "", "ou, nao"));
        reg.register(new HelpEntry("ou", "Operadores",
                "Operador logico OU (OR). Verdadeiro se pelo menos um for verdadeiro.",
                "<expr1> ou <expr2>", "se (x = 0) ou (x = 1) entao ...",
                "", "e, nao"));
        reg.register(new HelpEntry("nao", "Operadores",
                "Operador logico NAO (NOT). Inverte o valor logico.",
                "nao <expr>", "se nao (x > 0) entao ...",
                "", "e, ou"));

        reg.register(new HelpEntry("inteiro", "Tipos de Dados",
                "Tipo numerico para valores inteiros.", "var x: inteiro",
                "var\n  idade: inteiro\ninicio\n  idade <- 25",
                "Internamente usa long (64 bits).", "real, caractere, logico"));
        reg.register(new HelpEntry("real", "Tipos de Dados",
                "Tipo numerico para valores com decimais.", "var x: real",
                "var\n  preco: real\ninicio\n  preco <- 19.90",
                "Internamente usa double.", "inteiro, caractere, logico"));
        reg.register(new HelpEntry("caractere", "Tipos de Dados",
                "Tipo para cadeias de texto.", "var s: caractere",
                "var\n  nome: caractere\ninicio\n  nome <- \"Joao\"",
                "No Portugol moderno, use 'cadeia'.", "inteiro, real, logico"));
        reg.register(new HelpEntry("logico", "Tipos de Dados",
                "Tipo para valores verdadeiro/falso.", "var b: logico",
                "var\n  ativo: logico\ninicio\n  ativo <- verdadeiro",
                "", "inteiro, real, caractere"));

        return reg;
    }
}
