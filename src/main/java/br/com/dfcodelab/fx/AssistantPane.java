package br.com.dfcodelab.fx;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Assistente de Lógica — guia de referência da linguagem Portugol/VisualG.
 * Cada tópico tem descrição, código de exemplo e dica.
 * O botão "Carregar no Editor" insere o exemplo no editor de código.
 */
public class AssistantPane extends VBox {

    private final EditorPane editorPane;

    private final ListView<String> topicListView;
    private final Label topicTitle;
    private final Label topicDescription;
    private final Label topicTip;
    private final TextArea codeExample;
    private final Button loadCodeButton;
    private final VBox detailArea;

    private final List<Topic> topics;
    private int selectedIndex = -1;

    public AssistantPane(EditorPane editorPane) {
        this.editorPane = editorPane;
        this.topics = buildTopics();

        getStyleClass().add("assistant-pane");
        setSpacing(6);
        setPadding(new Insets(6));

        Label panelTitle = new Label("Assistente de Logica (F1)");
        panelTitle.setStyle("-fx-text-fill: #39ff66; -fx-font-weight: bold; -fx-font-size: 14px;");

        topicListView = new ListView<>();
        topicListView.getStyleClass().add("challenge-category-list");
        topicListView.setPrefHeight(180);

        Map<String, List<Integer>> byCategory = new LinkedHashMap<>();
        for (int i = 0; i < topics.size(); i++) {
            byCategory.computeIfAbsent(topics.get(i).category, k -> new ArrayList<>()).add(i);
        }
        List<Integer> topicIndexMap = new ArrayList<>();
        for (var entry : byCategory.entrySet()) {
            topicListView.getItems().add("── " + entry.getKey() + " ──");
            topicIndexMap.add(-1);
            for (int idx : entry.getValue()) {
                topicListView.getItems().add("  " + topics.get(idx).title);
                topicIndexMap.add(idx);
            }
        }

        topicListView.getSelectionModel().selectedIndexProperty().addListener((obs, old, newVal) -> {
            int listIdx = newVal.intValue();
            if (listIdx >= 0 && listIdx < topicIndexMap.size()) {
                int topicIdx = topicIndexMap.get(listIdx);
                if (topicIdx >= 0) {
                    showTopic(topicIdx);
                }
            }
        });

        topicTitle = new Label();
        topicTitle.setWrapText(true);
        topicTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #7ae9ff;");

        topicDescription = new Label();
        topicDescription.setWrapText(true);
        topicDescription.setStyle("-fx-text-fill: #b8f0c8;");

        topicTip = new Label();
        topicTip.setWrapText(true);
        topicTip.setStyle("-fx-text-fill: #ffc866; -fx-font-style: italic;");

        Label codeTitle = new Label("Exemplo:");
        codeTitle.setStyle("-fx-text-fill: #5dff9a; -fx-font-weight: bold;");

        codeExample = new TextArea();
        codeExample.setEditable(false);
        codeExample.setWrapText(false);
        codeExample.getStyleClass().add("console-area");
        codeExample.setPrefHeight(200);
        VBox.setVgrow(codeExample, Priority.ALWAYS);

        loadCodeButton = new Button("Carregar no Editor");
        loadCodeButton.setMaxWidth(Double.MAX_VALUE);
        loadCodeButton.setOnAction(e -> loadExampleInEditor());
        loadCodeButton.setDisable(true);

        detailArea = new VBox(6, topicTitle, topicDescription, topicTip,
                codeTitle, codeExample, loadCodeButton);
        detailArea.setPadding(new Insets(4));
        detailArea.setVisible(false);
        detailArea.setManaged(false);

        ScrollPane scroll = new ScrollPane(detailArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label emptyHint = new Label("Selecione um topico acima para ver\no guia completo com exemplo.");
        emptyHint.setWrapText(true);
        emptyHint.setStyle("-fx-text-fill: #3d5c4a; -fx-font-style: italic;");

        getChildren().addAll(panelTitle, topicListView, emptyHint, scroll);
    }

    private void showTopic(int index) {
        if (index < 0 || index >= topics.size()) return;
        selectedIndex = index;
        Topic t = topics.get(index);

        topicTitle.setText(t.title);
        topicDescription.setText(t.description);
        topicTip.setText("Dica: " + t.tip);
        codeExample.setText(t.exampleCode);
        loadCodeButton.setDisable(false);

        detailArea.setVisible(true);
        detailArea.setManaged(true);
    }

    private void loadExampleInEditor() {
        if (selectedIndex < 0 || selectedIndex >= topics.size()) return;
        Topic t = topics.get(selectedIndex);
        editorPane.setSourceCode(t.exampleCode);
        editorPane.getEditorController().setFileName("exemplo-" + t.id + ".alg");
    }

    // ── Modelo de tópico ──

    private record Topic(String id, String category, String title, String description,
                         String tip, String exampleCode) {}

    private static List<Topic> buildTopics() {
        List<Topic> list = new ArrayList<>();

        // ═══ Variaveis e Tipos ═══
        list.add(new Topic("variaveis", "Variaveis e Tipos",
                "Declarar Variaveis",
                "Variaveis sao espacos na memoria para armazenar dados.\n"
                + "Tipos disponiveis: inteiro, real, caractere, logico.\n"
                + "Declare na secao VAR, antes do INICIO.",
                "Nomes de variaveis nao podem ter espacos ou acentos. Use nomes descritivos.",
                """
                algoritmo "exemplo_variaveis"
                var
                  nome: caractere
                  idade: inteiro
                  altura: real
                  aprovado: logico
                inicio
                  nome <- "Maria"
                  idade <- 18
                  altura <- 1.65
                  aprovado <- verdadeiro

                  escreval("Nome: ", nome)
                  escreval("Idade: ", idade)
                  escreval("Altura: ", altura)
                  escreval("Aprovado: ", aprovado)
                fimalgoritmo"""));

        list.add(new Topic("constantes", "Variaveis e Tipos",
                "Constantes",
                "Constantes sao valores que nao mudam durante a execucao.\n"
                + "Use a secao CONST antes de VAR.",
                "Use constantes para valores fixos como PI, taxas, limites.",
                """
                algoritmo "exemplo_constantes"
                const
                  PI = 3.14159
                  MAX = 100
                var
                  raio, area: real
                inicio
                  raio <- 5
                  area <- PI * raio * raio
                  escreval("Area do circulo: ", area)
                fimalgoritmo"""));

        // ═══ Entrada e Saida ═══
        list.add(new Topic("leia-escreva", "Entrada e Saida",
                "Leia e Escreva",
                "LEIA captura dados do teclado e armazena na variavel.\n"
                + "ESCREVA mostra dados na tela (mesma linha).\n"
                + "ESCREVAL mostra e pula para a proxima linha.",
                "Use ESCREVAL para separar as saidas. ESCREVA nao pula linha.",
                """
                algoritmo "exemplo_io"
                var
                  nome: caractere
                  idade: inteiro
                inicio
                  escreva("Digite seu nome: ")
                  leia(nome)
                  escreva("Digite sua idade: ")
                  leia(idade)

                  escreval("Ola, ", nome, "!")
                  escreval("Voce tem ", idade, " anos.")
                fimalgoritmo"""));

        // ═══ Condicionais ═══
        list.add(new Topic("se-entao", "Condicionais",
                "Se / Entao / Senao",
                "Executa um bloco de codigo somente se a condicao for verdadeira.\n"
                + "SENAO e opcional e executa quando a condicao e falsa.\n"
                + "Pode aninhar varios SE dentro de outros.",
                "Sempre feche com FIMSE. Cuidado com a indentacao para nao se perder.",
                """
                algoritmo "exemplo_se"
                var
                  nota: real
                inicio
                  escreva("Digite a nota: ")
                  leia(nota)

                  se nota >= 7 entao
                    escreval("Aprovado!")
                  senao
                    se nota >= 5 entao
                      escreval("Recuperacao")
                    senao
                      escreval("Reprovado")
                    fimse
                  fimse
                fimalgoritmo"""));

        list.add(new Topic("escolha-caso", "Condicionais",
                "Escolha / Caso",
                "Alternativa ao SE para multiplas opcoes de um mesmo valor.\n"
                + "Cada CASO testa um valor especifico.\n"
                + "OUTROCASO executa se nenhum caso for atendido.",
                "Use ESCOLHA quando tiver muitas opcoes fixas (menu, dia da semana, etc.).",
                """
                algoritmo "exemplo_escolha"
                var
                  opcao: inteiro
                inicio
                  escreval("Menu:")
                  escreval("1 - Cadastrar")
                  escreval("2 - Consultar")
                  escreval("3 - Sair")
                  escreva("Opcao: ")
                  leia(opcao)

                  escolha opcao
                    caso 1
                      escreval("Cadastro selecionado")
                    caso 2
                      escreval("Consulta selecionada")
                    caso 3
                      escreval("Saindo...")
                    outrocaso
                      escreval("Opcao invalida!")
                  fimescolha
                fimalgoritmo"""));

        // ═══ Repeticao ═══
        list.add(new Topic("para", "Repeticao",
                "Laco Para",
                "Repete um bloco um numero definido de vezes.\n"
                + "A variavel contadora e incrementada automaticamente.\n"
                + "Use PASSO para incrementos diferentes de 1.",
                "Ideal quando voce sabe quantas vezes precisa repetir.",
                """
                algoritmo "exemplo_para"
                var
                  i, soma: inteiro
                inicio
                  soma <- 0
                  para i de 1 ate 10 faca
                    soma <- soma + i
                  fimpara

                  escreval("Soma de 1 a 10 = ", soma)

                  escreval("Contagem regressiva:")
                  para i de 10 ate 1 passo -1 faca
                    escreval(i)
                  fimpara
                fimalgoritmo"""));

        list.add(new Topic("enquanto", "Repeticao",
                "Laco Enquanto",
                "Repete ENQUANTO a condicao for verdadeira.\n"
                + "A condicao e testada ANTES de cada execucao.\n"
                + "Se for falsa logo no inicio, o bloco nao executa nenhuma vez.",
                "Cuidado com loops infinitos! Garanta que a condicao mudara.",
                """
                algoritmo "exemplo_enquanto"
                var
                  numero, soma: inteiro
                inicio
                  soma <- 0
                  escreva("Digite um numero (0 para parar): ")
                  leia(numero)

                  enquanto numero <> 0 faca
                    soma <- soma + numero
                    escreva("Digite um numero (0 para parar): ")
                    leia(numero)
                  fimenquanto

                  escreval("Soma total: ", soma)
                fimalgoritmo"""));

        list.add(new Topic("repita", "Repeticao",
                "Laco Repita",
                "Executa o bloco e DEPOIS testa a condicao.\n"
                + "Sempre executa pelo menos uma vez.\n"
                + "Para quando a condicao se torna verdadeira (inverso do ENQUANTO).",
                "Use REPITA quando precisar executar pelo menos uma vez (ex.: validacao).",
                """
                algoritmo "exemplo_repita"
                var
                  senha: caractere
                inicio
                  repita
                    escreva("Digite a senha: ")
                    leia(senha)
                    se senha <> "1234" entao
                      escreval("Senha incorreta! Tente novamente.")
                    fimse
                  ate senha = "1234"

                  escreval("Acesso liberado!")
                fimalgoritmo"""));

        // ═══ Vetores e Matrizes ═══
        list.add(new Topic("vetor", "Vetores e Matrizes",
                "Vetor (Array)",
                "Vetor armazena varios valores do mesmo tipo.\n"
                + "Indices comecam em 1 (nao em 0).\n"
                + "Declare com: vetor[1..N] de tipo.",
                "Sempre valide os limites do indice para evitar erros.",
                """
                algoritmo "exemplo_vetor"
                var
                  notas: vetor[1..5] de real
                  i: inteiro
                  soma: real
                inicio
                  para i de 1 ate 5 faca
                    escreva("Nota ", i, ": ")
                    leia(notas[i])
                  fimpara

                  soma <- 0
                  para i de 1 ate 5 faca
                    soma <- soma + notas[i]
                  fimpara

                  escreval("Media: ", soma / 5)
                fimalgoritmo"""));

        list.add(new Topic("matriz", "Vetores e Matrizes",
                "Matriz (Array 2D)",
                "Matriz e um vetor bidimensional (linhas x colunas).\n"
                + "Declare com: vetor[1..L, 1..C] de tipo.\n"
                + "Acesse com: m[linha, coluna].",
                "Use dois lacos FOR aninhados para percorrer toda a matriz.",
                """
                algoritmo "exemplo_matriz"
                var
                  m: vetor[1..3, 1..3] de inteiro
                  i, j: inteiro
                inicio
                  para i de 1 ate 3 faca
                    para j de 1 ate 3 faca
                      escreva("m[", i, ",", j, "]: ")
                      leia(m[i, j])
                    fimpara
                  fimpara

                  escreval("Diagonal principal:")
                  para i de 1 ate 3 faca
                    escreval("m[", i, ",", i, "] = ", m[i, i])
                  fimpara
                fimalgoritmo"""));

        // ═══ Funcoes e Procedimentos ═══
        list.add(new Topic("funcao", "Funcoes e Procedimentos",
                "Funcao",
                "Funcao e um bloco que recebe parametros e RETORNA um valor.\n"
                + "Declare com: funcao nome(params): tipo_retorno.\n"
                + "O retorno e feito atribuindo ao nome da funcao.",
                "Funcoes sao uteis para calculos reutilizaveis.",
                """
                algoritmo "exemplo_funcao"
                var
                  r: real

                funcao dobro(n: inteiro): inteiro
                var
                inicio
                  retorne n * 2
                fimfuncao

                funcao media(a, b: real): real
                var
                inicio
                  retorne (a + b) / 2
                fimfuncao

                inicio
                  escreval("Dobro de 7: ", dobro(7))
                  r <- media(8.5, 6.0)
                  escreval("Media: ", r)
                fimalgoritmo"""));

        list.add(new Topic("procedimento", "Funcoes e Procedimentos",
                "Procedimento",
                "Procedimento e como uma funcao, mas NAO retorna valor.\n"
                + "Use para executar acoes (exibir, processar, etc.).\n"
                + "Declare com: procedimento nome(params).",
                "Procedimentos organizam o codigo em blocos reutilizaveis.",
                """
                algoritmo "exemplo_procedimento"
                var
                  n: caractere

                procedimento saudacao(nome: caractere)
                var
                inicio
                  escreval("===================")
                  escreval("Bem-vindo, ", nome, "!")
                  escreval("===================")
                fimprocedimento

                procedimento linha()
                var
                inicio
                  escreval("-------------------")
                fimprocedimento

                inicio
                  escreva("Seu nome: ")
                  leia(n)
                  saudacao(n)
                  linha()
                  escreval("Programa finalizado.")
                fimalgoritmo"""));

        // ═══ Operadores ═══
        list.add(new Topic("operadores", "Operadores",
                "Operadores Aritmeticos e Logicos",
                "Aritmeticos: +, -, *, /, div (divisao inteira), mod (resto).\n"
                + "Relacionais: =, <>, >, <, >=, <=.\n"
                + "Logicos: e, ou, nao.\n"
                + "Atribuicao: <- (seta para a esquerda).",
                "DIV retorna a parte inteira. MOD retorna o resto da divisao.",
                """
                algoritmo "exemplo_operadores"
                var
                  a, b, q, r: inteiro
                  x: logico
                inicio
                  a <- 17
                  b <- 5

                  escreval("a + b = ", a + b)
                  escreval("a - b = ", a - b)
                  escreval("a * b = ", a * b)
                  escreval("a / b = ", a / b)
                  escreval("a div b = ", a div b)
                  escreval("a mod b = ", a mod b)

                  x <- (a > 10) e (b < 10)
                  escreval("a>10 E b<10? ", x)

                  x <- (a = 17) ou (b = 3)
                  escreval("a=17 OU b=3? ", x)

                  escreval("NAO verdadeiro = ", nao verdadeiro)
                fimalgoritmo"""));

        // ═══ Funcoes de Texto ═══
        list.add(new Topic("texto-basico", "Funcoes de Texto",
                "Funcoes de Texto Basicas",
                "compr(s) — retorna o comprimento da string.\n"
                + "copia(s, pos, qtd) — copia parte da string.\n"
                + "pos(sub, s) — posicao da substring em s.\n"
                + "maiusc(s) / minusc(s) — converte maiusculas/minusculas.",
                "Posicoes de string comecam em 1, nao em 0.",
                """
                algoritmo "exemplo_texto"
                var
                  frase, parte: caractere
                  tam, p: inteiro
                inicio
                  frase <- "Logica de Programacao"

                  tam <- compr(frase)
                  escreval("Comprimento: ", tam)

                  parte <- copia(frase, 1, 6)
                  escreval("Primeiras 6 letras: ", parte)

                  p <- pos("Prog", frase)
                  escreval("Posicao de 'Prog': ", p)

                  escreval("Maiusculo: ", maiusc(frase))
                  escreval("Minusculo: ", minusc(frase))
                fimalgoritmo"""));

        list.add(new Topic("texto-conversao", "Funcoes de Texto",
                "Conversao de Tipos",
                "numpcarac(n) — numero para caractere.\n"
                + "caracpnum(s) — caractere para numero.\n"
                + "asc(c) — codigo ASCII do caractere.\n"
                + "carac(n) — caractere do codigo ASCII.",
                "Use numpcarac/caracpnum para converter entre texto e numeros.",
                """
                algoritmo "exemplo_conversao"
                var
                  n: inteiro
                  s: caractere
                  c: caractere
                inicio
                  n <- 42
                  s <- numpcarac(n)
                  escreval("Numero como texto: ", s)

                  s <- "123"
                  n <- caracpnum(s)
                  escreval("Texto como numero: ", n)
                  escreval("Somando 10: ", n + 10)

                  c <- "A"
                  escreval("ASCII de A: ", asc(c))
                  escreval("Caractere 65: ", carac(65))
                fimalgoritmo"""));

        list.add(new Topic("texto-avancado", "Funcoes de Texto",
                "Manipulacao Avancada de Texto",
                "Combine funcoes de texto para resolver problemas complexos.\n"
                + "Percorra caractere por caractere com COPIA dentro de um PARA.\n"
                + "Conte ocorrencias, inverta strings, verifique palindromos.",
                "Decomponha o problema: primeiro extraia, depois processe, depois junte.",
                """
                algoritmo "exemplo_texto_avancado"
                var
                  frase, invertida, ch: caractere
                  i, tam: inteiro
                  vogais: inteiro
                inicio
                  escreva("Digite uma frase: ")
                  leia(frase)
                  tam <- compr(frase)

                  // Inverter a string
                  invertida <- ""
                  para i de tam ate 1 passo -1 faca
                    invertida <- invertida + copia(frase, i, 1)
                  fimpara
                  escreval("Invertida: ", invertida)

                  // Contar vogais
                  vogais <- 0
                  para i de 1 ate tam faca
                    ch <- minusc(copia(frase, i, 1))
                    se (ch="a") ou (ch="e") ou (ch="i") ou (ch="o") ou (ch="u") entao
                      vogais <- vogais + 1
                    fimse
                  fimpara
                  escreval("Total de vogais: ", vogais)
                fimalgoritmo"""));

        return list;
    }
}
