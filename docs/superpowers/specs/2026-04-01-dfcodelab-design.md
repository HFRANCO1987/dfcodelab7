# DFCODELAB - Design Spec

Sistema TUI para aprendizado de logica de programacao, similar ao VisuAlg, construido com Tambo UI e Java 21.

## Visao Geral

DFCODELAB e um ambiente de aprendizado de logica de programacao em terminal, com:

- Interpretador Portugol (sintaxe classica VisuAlg + moderna Portugol Studio)
- IDE TUI com editor, console, painel de variaveis e breakpoints
- Execucao passo-a-passo com historico de estados (back)
- Visualizacao de estruturas de dados (vetores como barras, matrizes como grids, fluxogramas)
- Engine de desafios com 60 exercicios embutidos + pacotes externos
- Help integrado com exemplos para cada funcao/estrutura
- Traducao de codigo Portugol para Java (extensivel para outras linguagens)
- Tema dark

## Publico-alvo

- Estudantes de faculdade/tecnico (disciplina de logica de programacao)
- Iniciantes autodidatas
- Treinamento interno de novos devs

## Stack Tecnica

- Java 21
- Tambo UI (tamboui-tui, tamboui-toolkit, tamboui-css) - framework TUI
- ANTLR4 - parser das gramaticas Portugol
- Jackson - parsing JSON dos desafios
- SnakeYAML - configuracao

---

## 1. Arquitetura e Estrutura do Projeto

Arquitetura MVC seguindo o padrao do Tambo UI.

```
dfcodelab/
├── pom.xml
├── src/main/antlr4/
│   ├── VisuAlgLexer.g4                  # Gramatica lexica VisuAlg classico
│   ├── VisuAlgParser.g4                 # Gramatica sintatica VisuAlg classico
│   ├── PortugolLexer.g4                 # Gramatica lexica Portugol moderno
│   └── PortugolParser.g4               # Gramatica sintatica Portugol moderno
├── src/main/java/br/com/dfcodelab/
│   ├── DFCodeLabApp.java               # Entry point
│   │
│   ├── lang/                            # Interpretador Portugol
│   │   ├── ast/                         # Nos da AST (Program, VarDecl, Assignment, If, While, For, etc.)
│   │   ├── parser/
│   │   │   ├── VisuAlgTranslator.java   # Visitor ANTLR -> AST (sintaxe classica)
│   │   │   └── PortugolTranslator.java  # Visitor ANTLR -> AST (sintaxe moderna)
│   │   ├── interpreter/
│   │   │   ├── Interpreter.java         # Executor da AST com controle step-by-step
│   │   │   ├── Environment.java         # Escopo de variaveis e memoria
│   │   │   ├── ExecutionState.java      # Snapshot do estado (para historico)
│   │   │   └── DebugController.java     # Breakpoints, play/pause/step/back
│   │   ├── transpiler/
│   │   │   ├── Transpiler.java          # Interface: AST -> String
│   │   │   └── JavaTranspiler.java      # Traduz AST -> Java
│   │   └── types/                       # Sistema de tipos (inteiro, real, caractere, logico, vetor, matriz)
│   │
│   ├── challenge/                       # Engine de desafios
│   │   ├── Challenge.java               # Modelo (descricao, nivel, inputs esperados, outputs)
│   │   ├── ChallengeLoader.java         # Carrega embutidos + externos (JSON)
│   │   ├── ChallengeValidator.java      # Executa e compara output
│   │   └── ProgressTracker.java         # Progresso do aluno (salva em ~/.dfcodelab/)
│   │
│   ├── help/                            # Sistema de help
│   │   ├── HelpEntry.java              # Modelo (descricao, sintaxe, exemplo, dicas)
│   │   ├── HelpRegistry.java           # Registro de todas as entradas de help
│   │   └── HelpLoader.java             # Carrega entries de funcoes, estruturas, operadores
│   │
│   ├── controller/                      # Controllers MVC (Tambo UI)
│   │   ├── EditorController.java        # Estado do editor (codigo, cursor, syntax highlight)
│   │   ├── ExecutionController.java     # Estado da execucao (variaveis, linha atual, historico)
│   │   ├── ChallengeController.java     # Estado dos desafios (lista, filtros, progresso)
│   │   └── AppController.java           # Navegacao entre telas, estado global
│   │
│   ├── view/                            # Views TUI
│   │   ├── IDEView.java                 # Tela principal (editor + variaveis + console)
│   │   ├── ChallengeListView.java       # Tela de selecao de desafios
│   │   ├── ChallengeDetailView.java     # Desafio com enunciado + editor + validacao
│   │   ├── FlowchartView.java           # Mini-fluxograma do algoritmo
│   │   ├── DataStructureView.java       # Visualizacao de vetores/matrizes
│   │   ├── HelpView.java               # Tela de referencia navegavel
│   │   ├── widgets/
│   │   │   ├── CodeEditorWidget.java    # Editor com syntax highlight e line numbers
│   │   │   ├── VariableWatchWidget.java # Painel de variaveis em tempo real
│   │   │   ├── ConsoleWidget.java       # Console de entrada/saida
│   │   │   ├── TranslationWidget.java   # Painel de traducao (F3)
│   │   │   ├── FlowchartWidget.java     # Renderiza fluxograma em box-drawing
│   │   │   ├── BarChartWidget.java      # Vetor como barras
│   │   │   └── GridWidget.java          # Matriz como grid
│   │   └── theme/
│   │       └── DarkTheme.java           # Tema dark
│   │
│   ├── handler/
│   │   ├── EditorKeyHandler.java        # Atalhos do editor (ctrl+s, ctrl+r, etc.)
│   │   └── NavigationHandler.java       # Navegacao entre telas
│   │
│   └── config/
│       ├── AppConfig.java               # Configuracoes (tema, velocidade, sintaxe padrao)
│       └── ConfigManager.java           # Le/escreve ~/.dfcodelab/config.yaml
│
├── src/main/resources/
│   ├── challenges/                      # Desafios embutidos
│   │   ├── 01-variaveis/
│   │   ├── 02-condicoes/
│   │   ├── 03-repeticao/
│   │   ├── 04-vetores/
│   │   ├── 05-matrizes/
│   │   ├── 06-funcoes/
│   │   └── 07-registros/
│   ├── help/                            # Entradas de help em JSON
│   └── theme/
│       └── dark.tcss                    # Tema CSS do Tambo UI
```

---

## 2. Interpretador Portugol

### 2.1 Tipos de Dados

| Tipo | Classico | Moderno | Java interno |
|------|----------|---------|--------------|
| Inteiro | `inteiro` | `inteiro` | `long` |
| Real | `real` | `real` | `double` |
| Caractere | `caractere` | `cadeia` | `String` |
| Logico | `logico` | `logico` | `boolean` |
| Vetor | `vetor[1..10] de inteiro` | `inteiro v[10]` | `array` |
| Matriz | `vetor[1..3,1..3] de inteiro` | `inteiro m[3][3]` | `array 2D` |

### 2.2 Estruturas Suportadas

| Estrutura | Classico | Moderno |
|-----------|----------|---------|
| Variaveis | `var a: inteiro` | `inteiro a` |
| Atribuicao | `a <- 5` | `a = 5` |
| Entrada | `leia(a)` | `leia(a)` |
| Saida | `escreva() / escreval()` | `escreva() / escreval()` |
| Se/Senao | `se...entao...senao...fimse` | `se(...){...}senao{...}` |
| Escolha | `escolha...caso...fimescolha` | `escolha(...){caso...:}` |
| Para | `para i de 1 ate 10 faca` | `para(i=1;i<=10;i++){}` |
| Enquanto | `enquanto...faca...fimenquanto` | `enquanto(...){...}` |
| Repita | `repita...ate` | `faca{...}enquanto(...)` |
| Funcao | `funcao soma(): inteiro` | `funcao inteiro soma(){}` |
| Procedimento | `procedimento exibir()` | `funcao vazio exibir(){}` |

### 2.3 Operadores

- Aritmeticos: `+`, `-`, `*`, `/`, `%` (mod), `^` (potencia)
- Relacionais: `=`, `<>` (ou `!=`), `>`, `<`, `>=`, `<=`
- Logicos: `e` (and), `ou` (or), `nao` (not)

### 2.4 Funcoes Embutidas

| Categoria | Funcoes |
|-----------|---------|
| Matematica | `abs()`, `raiz()`, `pot()`, `arred()`, `trunc()` |
| String | `compr()`, `copia()`, `pos()`, `maiusc()`, `minusc()` |
| Conversao | `intParaReal()`, `realParaInt()`, `intParaChar()` |
| Utilidade | `aleatorio()`, `limpatela()` |

### 2.5 Execucao Step-by-Step

O interpretador mantem uma pilha de estados (`ExecutionState`):

```java
ExecutionState {
    int currentLine;              // linha sendo executada
    Environment variables;        // snapshot das variaveis
    CallStack callStack;          // pilha de chamadas de funcoes
    List<String> consoleOutput;   // saida do console
    Instant timestamp;            // quando o estado foi capturado
}
```

Modos de execucao:

| Modo | Descricao |
|------|-----------|
| Run | Executa tudo ate o fim (ou breakpoint) |
| Step | Executa uma linha e pausa |
| Step Over | Executa funcao inteira sem entrar nela |
| Step Into | Entra dentro da funcao |
| Back | Volta ao estado anterior (via pilha de historico) |
| Velocidade | Ajustavel (0.5x, 1x, 2x, 5x) para execucao automatica |

AST unificada: ambas as sintaxes geram a mesma AST, o interpretador e um so.

---

## 3. Telas e Layout

### 3.1 Tela Principal - IDE

```
┌─ DFCODELAB ─── arquivo: soma.alg ─── [Classico] ─── Parado ─────┐
│┌─ Editor ─────────────────────┐┌─ Variaveis ─────────────────────┐│
││  1 | algoritmo "soma"        ││ Nome       Tipo     Valor       ││
││  2 | var                     ││ a          inteiro  5           ││
││  3 |   a, b: inteiro         ││ b          inteiro  3           ││
││  4 |   resultado: inteiro    ││ resultado  inteiro  8           ││
││  5 | inicio                  ││                                 ││
││> 6 |   escreval(resultado)   ├├─ Visualizacao ──────────────────┤│
││  7 | fimalgoritmo            ││ [Nenhuma estrutura para exibir] ││
│├──────────────────────────────┤└──────────────────────────────────┘│
││ Breakpoint: linha 6          │                                   │
│└──────────────────────────────┘                                   │
│┌─ Console ────────────────────────────────────────────────────────┐│
││ > Digite a: 5                                                    ││
││ > Digite b: 3                                                    ││
││ > Soma: 8                                                        ││
│└──────────────────────────────────────────────────────────────────┘│
│ F1 Help  F5 Run  F6 Step  F7 Over  F8 Back  F9 Breakpoint       │
│ Ctrl+N Novo  Ctrl+O Abrir  Ctrl+S Salvar  Tab Desafios  Q Sair  │
└───────────────────────────────────────────────────────────────────┘
```

### 3.2 Tela de Desafios - Lista

```
┌─ DFCODELAB ─── Desafios ─────────────────────────────────────────┐
│                                                                   │
│  Nivel          Concluidos    Progresso                           │
│  1. Variaveis       5/8       ████████░░ 62%                     │
│  2. Condicoes       2/10      ██░░░░░░░░ 20%                     │
│  3. Repeticao       0/12      ░░░░░░░░░░  0%                     │
│  4. Vetores         0/8       ░░░░░░░░░░  0%                     │
│  5. Matrizes        0/6       ░░░░░░░░░░  0%                     │
│  6. Funcoes         0/10      ░░░░░░░░░░  0%                     │
│  7. Registros       0/6       ░░░░░░░░░░  0%                     │
│                                                                   │
│  Total: 7/60 ██░░░░░░░░ 11%                                     │
│                                                                   │
│  [P] Pacotes externos   [R] Resetar progresso                    │
│  [Enter] Abrir nivel    [Tab] IDE    [Q] Sair                    │
└───────────────────────────────────────────────────────────────────┘
```

### 3.3 Tela de Desafio - Detalhe

```
┌─ Desafio 1.3: Troca de Valores ─── Dificuldade: **  ─────────────┐
│┌─ Enunciado ──────────────────────────────────────────────────────┐│
││ Leia dois valores inteiros e troque os valores entre eles.       ││
││ Exiba os valores apos a troca.                                   ││
││                                                                  ││
││ Entrada: 5 3          Saida esperada: 3 5                        ││
│└──────────────────────────────────────────────────────────────────┘│
│┌─ Editor ─────────────────────┐┌─ Resultado ─────────────────────┐│
││  1 | algoritmo "troca"       ││                                  ││
││  2 | var                     ││  Teste 1: Passou                 ││
││  3 |   a, b, aux: inteiro    ││  Entrada: 5 3                    ││
││  4 | inicio                  ││  Esperado: 3 5                   ││
││  5 |   leia(a, b)            ││  Obtido:   3 5                   ││
││  6 |   aux <- a              ││                                  ││
││  7 |   a <- b                ││  Teste 2: Passou                 ││
││  8 |   b <- aux              ││  Entrada: 10 20                  ││
││  9 |   escreval(a, b)        ││  Esperado: 20 10                 ││
││ 10 | fimalgoritmo            ││  Obtido:   20 10                 ││
│└──────────────────────────────┘│                                  ││
│                                │  Desafio completo!               ││
│                                └──────────────────────────────────┘│
│ F5 Executar  F10 Validar  [<-] Voltar  [->] Proximo desafio     │
└───────────────────────────────────────────────────────────────────┘
```

### 3.4 Tela de Visualizacao de Estruturas

```
┌─ Visualizacao ─── Bubble Sort ─── Passo 4/15 ────────────────────┐
│                                                                   │
│  Vetor v[5]:                                                      │
│                                                                   │
│  ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐                             │
│  | 2  | | 3  | |> 7 | |> 5 | | 9  |    Comparando v[3] e v[4]  │
│  ├────┤ ├────┤ ├────┤ ├────┤ ├────┤    7 > 5 -> Troca!          │
│  | ## | |### | |####| |####| |####|                               │
│  | ## | |### | |####| |####| |####|                               │
│  |    | |### | |####| |####| |####|                               │
│  |    | |    | |####| |    | |####|                               │
│  |    | |    | |####| |    | |####|                               │
│  |    | |    | |    | |    | |####|                               │
│  └────┘ └────┘ └────┘ └────┘ └────┘                             │
│  [0]     [1]     [2]     [3]     [4]                             │
│                                                                   │
│  Trocas: 3    Comparacoes: 4    Iteracao: 1 de 4                 │
│                                                                   │
│ F5 Play  F6 Step  F8 Back  [+/-] Velocidade: 1x  [ESC] Voltar   │
└───────────────────────────────────────────────────────────────────┘
```

### 3.5 Tela de Help / Referencia

```
┌─ Referencia ─────────────────────────────────────────────────────┐
│  Categorias            │  Funcoes Matematicas                    │
│                        │                                         │
│  > Estruturas          │  abs(x)     Valor absoluto              │
│    Funcoes Matematicas │  raiz(x)    Raiz quadrada               │
│    Funcoes String      │  pot(b,e)   Potenciacao                 │
│    Funcoes Conversao   │  arred(x)   Arredondamento              │
│    Operadores          │  trunc(x)   Truncamento                 │
│    Tipos de Dados      │                                         │
│                        │  [Enter] Ver detalhes + exemplo         │
│                        │                                         │
│ [setas] Navegar  [Enter] Detalhe  [F1] No editor  [ESC] Fechar  │
└───────────────────────────────────────────────────────────────────┘
```

### 3.6 Painel de Traducao (F3)

```
┌─ Editor (Portugol) ───────────┬─ Traducao (Java) ────────────────┐
│  1 | algoritmo "soma"         │  1 | import java.util.Scanner;   │
│  2 | var                      │  2 |                              │
│  3 |   a, b: inteiro          │  3 | public class Soma {          │
│  4 |   resultado: inteiro     │  4 |   public static void main(  │
│  5 | inicio                   │  5 |       String[] args) {       │
│  6 |   escreva("Digite a: ")  │  6 |     Scanner sc =            │
│  7 |   leia(a)                │  7 |       new Scanner(System.in);│
│  8 |   escreva("Digite b: ")  │  8 |     int a, b, resultado;    │
│  9 |   leia(b)                │  9 |     System.out.print(        │
│ 10 |   resultado <- a + b     │ 10 |       "Digite a: ");        │
│ 11 |   escreval(resultado)    │ 11 |     a = sc.nextInt();       │
│ 12 | fimalgoritmo             │ 12 |     // ...                   │
│    |                          │ 13 |   }                          │
│    |                          │ 14 | }                            │
├────┴──────────────────────────┴──────────────────────────────────┤
│ F3 Fechar traducao  F4 Copiar codigo  [L] Linguagem: Java       │
└──────────────────────────────────────────────────────────────────┘
```

Highlight sincronizado: cursor no Portugol destaca linha correspondente no Java.
Atualizacao em tempo real conforme o aluno edita.

### 3.7 Atalhos Globais

| Tecla | Acao |
|-------|------|
| F1 | Help contextual (sobre palavra no cursor) |
| F3 | Abrir/fechar painel de traducao |
| F4 | Copiar codigo traduzido |
| F5 | Run / Play |
| F6 | Step (proxima linha) |
| F7 | Step Over (pula funcao) |
| F8 | Back (volta estado anterior) |
| F9 | Toggle breakpoint |
| +/- | Velocidade de execucao |
| L | Trocar linguagem de traducao |
| Ctrl+N | Novo arquivo |
| Ctrl+O | Abrir arquivo |
| Ctrl+S | Salvar |
| Tab | Alternar IDE / Desafios |
| Q | Sair |

---

## 4. Sistema de Help

### 4.1 Formas de acesso

- `help <termo>` no console
- F1 com cursor sobre uma palavra-chave no editor
- Tela dedicada de referencia navegavel por categorias

### 4.2 Conteudo de cada entrada

- Descricao do que faz
- Sintaxe (assinatura)
- Exemplo de codigo executavel
- Dicas e funcoes relacionadas

### 4.3 Cobertura

- Funcoes embutidas (raiz, abs, compr, etc.)
- Estruturas da linguagem (se, para, enquanto, funcao, procedimento)
- Operadores (e, ou, nao, mod)
- Tipos de dados

### 4.4 Exemplo de help contextual (F1 sobre `raiz`)

```
┌─ Help: raiz() ───────────────────────────────────────┐
│                                                       │
│  Calcula a raiz quadrada de um numero.                │
│                                                       │
│  Sintaxe:  raiz(valor: real) : real                   │
│                                                       │
│  Exemplo:                                             │
│  ┌──────────────────────────────────┐                 │
│  | var                              |                 │
│  |   x: real                        |                 │
│  | inicio                           |                 │
│  |   x <- raiz(25)                  |                 │
│  |   escreval(x)  // Saida: 5.0     |                 │
│  └──────────────────────────────────┘                 │
│                                                       │
│  Dica: Para outras potencias, use pot(base, exp)      │
│                                                       │
│  [ESC] Fechar    [<-/->] Navegar funcoes              │
└───────────────────────────────────────────────────────┘
```

---

## 5. Engine de Desafios

### 5.1 Formato JSON

```json
{
  "id": "1.3",
  "title": "Troca de Valores",
  "level": "variaveis",
  "difficulty": 2,
  "description": "Leia dois valores inteiros e troque os valores entre eles. Exiba os valores apos a troca.",
  "hint": "Use uma variavel auxiliar para guardar um dos valores temporariamente.",
  "test_cases": [
    { "input": ["5", "3"], "expected_output": ["3", "5"] },
    { "input": ["10", "20"], "expected_output": ["20", "10"] },
    { "input": ["-1", "0"], "expected_output": ["0", "-1"] }
  ],
  "starter_code": {
    "visualg": "algoritmo \"troca\"\nvar\n\ninicio\n\nfimalgoritmo",
    "portugol": "programa {\n  funcao inicio() {\n\n  }\n}"
  },
  "tags": ["variavel", "atribuicao", "troca"]
}
```

### 5.2 Niveis embutidos

| Nivel | Tema | Qtd | Conceitos |
|-------|------|-----|-----------|
| 1 | Variaveis | 8 | Tipos, atribuicao, entrada/saida |
| 2 | Condicoes | 10 | Se/senao, escolha, operadores logicos |
| 3 | Repeticao | 12 | Para, enquanto, repita, contadores |
| 4 | Vetores | 8 | Declaracao, percorrer, busca, ordenacao |
| 5 | Matrizes | 6 | 2D, percorrer, diagonal, transposta |
| 6 | Funcoes | 10 | Parametros, retorno, recursao |
| 7 | Registros | 6 | Tipos compostos, vetores de registros |

### 5.3 Validacao

- Executa o codigo do aluno com cada test_case
- Compara stdout com expected_output (trim, case-insensitive configuravel)
- Timeout por execucao: default 5 segundos (evita loops infinitos)
- Mostra diff colorido quando falha (esperado vs obtido)

### 5.4 Pacotes externos

Professor cria pasta com JSONs no mesmo formato:
- Carrega via flag: `dfcodelab --challenges=/caminho/pacote/`
- Ou coloca em `~/.dfcodelab/challenges/`

### 5.5 Progresso do aluno

Salvo em `~/.dfcodelab/progress.json`:

```json
{
  "challenges": {
    "1.3": { "status": "completed", "attempts": 2, "completed_at": "2026-04-01" },
    "1.4": { "status": "in_progress", "attempts": 1 }
  },
  "stats": {
    "total_completed": 7,
    "streak_days": 3,
    "total_time_minutes": 145
  }
}
```

---

## 6. Traducao de Codigo

### 6.1 Arquitetura

Interface `Transpiler` recebe AST unificada e gera codigo na linguagem alvo:

```
lang/transpiler/
├── Transpiler.java              # Interface: AST -> String
├── JavaTranspiler.java          # Traduz AST -> Java
└── (futuro)
    ├── PythonTranspiler.java
    ├── CSharpTranspiler.java
    ├── JavaScriptTranspiler.java
    └── GoTranspiler.java
```

### 6.2 Funcionalidades

- F3 abre/fecha painel de traducao
- F4 copia codigo traduzido para clipboard
- L troca linguagem alvo (Java, futuras)
- Highlight sincronizado entre Portugol e linguagem alvo
- Atualizacao em tempo real conforme edicao

---

## 7. Configuracao e Persistencia

### 7.1 Estrutura em ~/.dfcodelab/

```
~/.dfcodelab/
├── config.yaml          # Configuracoes do app
├── progress.json        # Progresso nos desafios
├── challenges/          # Pacotes externos de desafios
│   └── pacote-professor/
├── files/               # Arquivos do aluno salvos
│   ├── soma.alg
│   └── ordenacao.ptg
└── history/             # Historico de execucoes (opcional)
```

### 7.2 config.yaml

```yaml
editor:
  syntax: visualg          # visualg | portugol
  tab_size: 4
  line_numbers: true
  auto_save: true

execution:
  speed: 1.0               # 0.5, 1.0, 2.0, 5.0
  timeout: 5000            # ms por execucao
  max_history: 100         # estados guardados para back

translation:
  language: java           # linguagem padrao do painel F3
  auto_open: false         # abrir painel automaticamente

theme:
  mode: dark               # dark (unico por agora)
  highlight_color: cyan
  error_color: red
  success_color: green

challenges:
  external_paths:          # caminhos extras de desafios
    - /caminho/pacote1
    - /caminho/pacote2
```

### 7.3 Extensoes de arquivo

| Extensao | Sintaxe |
|----------|---------|
| .alg | VisuAlg classico |
| .ptg | Portugol moderno |

Detecta automaticamente a sintaxe ao abrir, baseado na extensao.

---

## 8. Tema Dark

Cores base:
- Fundo: preto
- Texto: cinza claro
- Bordas: dim
- Destaques: cyan
- Erros: vermelho
- Sucesso: verde
- Linha atual: destaque amarelo
- Breakpoint: vermelho
- Palavras-chave: cyan bold
- Strings: verde
- Numeros: magenta
- Comentarios: cinza dim

Definido via arquivo TCSS do Tambo UI (`dark.tcss`).
