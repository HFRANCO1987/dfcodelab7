package br.com.dfcodelab.lang;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ErrorAnalyzer {

    public record ErrorHint(String message, String suggestion, String example) {}

    private static final List<ErrorPattern> PATTERNS = new ArrayList<>();

    static {
        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)variavel.*nao.*declarada|undeclared.*variable|nao.*encontrad[ao].*'(\\w+)'"),
                "Variavel nao declarada",
                "Declare a variavel na secao 'var' antes de usar.\n" +
                "Verifique se o nome esta escrito corretamente.",
                "var\n  minhaVar: inteiro"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)token.*fimalgoritmo|expecting.*fimalgoritmo|EOF"),
                "Falta 'fimalgoritmo'",
                "Todo programa deve terminar com 'fimalgoritmo'.\n" +
                "Verifique se nao falta fechar algum bloco (fimse, fimpara, etc).",
                "algoritmo \"meu\"\nvar\ninicio\n  ...\nfimalgoritmo"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*fimse|fimse.*esperado"),
                "Falta 'fimse'",
                "Todo bloco 'se' deve ser fechado com 'fimse'.\n" +
                "Se tiver se aninhado, cada um precisa do seu fimse.",
                "se x > 0 entao\n  escreval(\"positivo\")\nfimse"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*fimpara|fimpara.*esperado"),
                "Falta 'fimpara'",
                "Todo bloco 'para' deve ser fechado com 'fimpara'.",
                "para i de 1 ate 10 faca\n  escreval(i)\nfimpara"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*fimenquanto|fimenquanto.*esperado"),
                "Falta 'fimenquanto'",
                "Todo bloco 'enquanto' deve ser fechado com 'fimenquanto'.",
                "enquanto x > 0 faca\n  ...\nfimenquanto"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)tipo.*incompativel|type.*mismatch|nao.*pode.*converter"),
                "Tipos incompativeis",
                "Voce esta tentando usar um tipo onde outro e esperado.\n" +
                "Ex: atribuir texto a inteiro, ou comparar tipos diferentes.",
                "var x: inteiro\nx <- 10  // correto\nx <- \"abc\"  // ERRO!"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*entao|entao.*esperado"),
                "Falta 'entao' apos a condicao do se",
                "A sintaxe do se e: se <condicao> entao",
                "se x > 0 entao\n  ...\nfimse"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*faca|faca.*esperado"),
                "Falta 'faca' no laco",
                "Lacos para/enquanto precisam de 'faca' antes do bloco.",
                "para i de 1 ate 10 faca\n  ...\nfimpara"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*de|de.*esperado"),
                "Falta 'de' no laco para",
                "A sintaxe e: para <var> de <inicio> ate <fim> faca",
                "para i de 1 ate 10 faca"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*ate|ate.*esperado"),
                "Falta 'ate' no laco para",
                "A sintaxe e: para <var> de <inicio> ate <fim> faca",
                "para i de 1 ate 10 faca"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)divisao.*zero|division.*zero|ArithmeticException"),
                "Divisao por zero",
                "Voce tentou dividir um numero por zero.\n" +
                "Verifique o divisor antes de dividir.",
                "se divisor <> 0 entao\n  resultado <- num / divisor\nfimse"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)indice.*fora|index.*out.*bound|ArrayIndex"),
                "Indice fora dos limites do vetor",
                "O indice que voce usou esta fora do tamanho do vetor.\n" +
                "Verifique os limites declarados.",
                "var v: vetor[1..10] de inteiro\n// Use indices de 1 ate 10 apenas"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)expecting.*'\\('|parentese.*esperado"),
                "Falta parentese",
                "Verifique se abriu e fechou todos os parenteses.\n" +
                "Funcoes como leia() e escreval() precisam de parenteses.",
                "escreval(\"Ola mundo\")\nleia(nome)"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)no viable alternative|input.*mismatch"),
                "Erro de sintaxe",
                "O comando nao foi reconhecido. Verifique:\n" +
                "- Palavras reservadas estao corretas?\n" +
                "- Falta algum simbolo (<-, parentese, aspas)?\n" +
                "- A indentacao esta correta?",
                null
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)tempo\\s*limite|timeout"),
                "Tempo limite da execucao",
                "No modo Run (F5) existe limite de tempo na configuracao. No passo a passo (F6) ele nao vale. " +
                "Se usou F5, tente F6 ou aumente o timeout no arquivo de configuracao.",
                null
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)entrada invalida em leia"),
                "Tipo da entrada nao confere com a variavel",
                "Na linha indicada, leia() esperava outro tipo. Para inteiro use so numeros; para real use ponto (3.5); para logico use verdadeiro ou falso.",
                "var idade: inteiro\ninicio\n  leia(idade)  // digite 18, nao dezoito\nfimalgoritmo"
        ));

        PATTERNS.add(new ErrorPattern(
                Pattern.compile("(?i)linha\\s+(\\d+)"),
                null,
                null,
                null
        ));
    }

    public static ErrorHint analyze(String errorMessage) {
        if (errorMessage == null || errorMessage.isEmpty()) return null;

        for (ErrorPattern pattern : PATTERNS) {
            Matcher m = pattern.regex.matcher(errorMessage);
            if (m.find() && pattern.title != null) {
                return new ErrorHint(pattern.title, pattern.suggestion, pattern.example);
            }
        }

        return new ErrorHint(
                "Erro no algoritmo",
                "Revise sintaxe, variaveis na secao var, fechamento de blocos (fimse, fimpara) e pares de aspas/parenteses. Use F1 Assist para exemplos.",
                null
        );
    }

    private record ErrorPattern(Pattern regex, String title, String suggestion, String example) {}
}
