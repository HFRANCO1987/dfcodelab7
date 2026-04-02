package br.com.dfcodelab.fx;

import br.com.dfcodelab.AppMetadata;
import br.com.dfcodelab.config.AppConfig;
import br.com.dfcodelab.controller.ChallengeController;
import br.com.dfcodelab.controller.EditorController;
import br.com.dfcodelab.controller.ExecutionController;
import br.com.dfcodelab.lang.interpreter.DebugController;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class MainWindow extends BorderPane {

    private final EditorController editorController;
    private final ExecutionController executionController;
    private final ChallengeController challengeController;
    private final AppConfig config;

    private final EditorPane editorPane;
    private final ConsolePane consolePane;
    private final ChallengesPane challengesPane;
    private final VariablesPane variablesPane;
    private final AssistantPane assistantPane;

    private final TabPane rightTabPane;
    private final Tab assistantTab;
    private final Tab challengesTab;
    private final Tab variablesTab;

    private final Label fileNameLabel;
    private final Label statusLabel;

    private Timeline pollingTimeline;
    private File currentFile;

    public MainWindow(EditorController editorController,
                      ExecutionController executionController,
                      ChallengeController challengeController,
                      AppConfig config) {
        this.editorController = editorController;
        this.executionController = executionController;
        this.challengeController = challengeController;
        this.config = config;

        this.editorPane = new EditorPane(editorController);
        this.consolePane = new ConsolePane(executionController);
        this.challengesPane = new ChallengesPane(challengeController, editorPane);
        this.variablesPane = new VariablesPane();
        this.assistantPane = new AssistantPane(editorPane);

        getStyleClass().add("main-window");

        MenuBar menuBar = buildMenuBar();

        // --- Header ---
        Label titleLabel = new Label("DFCODELAB");
        titleLabel.setStyle("-fx-text-fill: #39ff66; -fx-font-weight: bold; -fx-font-size: 15px;");

        Label versionLabel = new Label("v" + AppMetadata.version());
        versionLabel.setStyle("-fx-text-fill: #3d5c4a; -fx-font-size: 12px;");

        fileNameLabel = new Label(editorController.getFileName());
        fileNameLabel.setStyle("-fx-text-fill: #b8f0c8; -fx-font-size: 12px;");

        statusLabel = new Label("");
        statusLabel.getStyleClass().add("status-indicator");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        HBox header = new HBox(12, titleLabel, versionLabel,
                headerSpacer, statusLabel, spacer2,
                fileNameLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(4, 12, 4, 12));
        header.getStyleClass().add("header-bar");

        VBox topContainer = new VBox(menuBar, header);
        setTop(topContainer);

        // --- Right panel ---
        variablesTab = new Tab("Variaveis", variablesPane);
        variablesTab.setClosable(false);

        assistantTab = new Tab("Assistente (F1)", assistantPane);
        assistantTab.setClosable(false);

        challengesTab = new Tab("Desafios (F2)", challengesPane);
        challengesTab.setClosable(false);

        rightTabPane = new TabPane(variablesTab, assistantTab, challengesTab);
        rightTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        rightTabPane.getSelectionModel().select(variablesTab);

        // --- Center ---
        SplitPane leftSplit = new SplitPane(editorPane, consolePane);
        leftSplit.setOrientation(Orientation.VERTICAL);
        leftSplit.setDividerPositions(0.72);

        SplitPane centerSplit = new SplitPane(leftSplit, rightTabPane);
        centerSplit.setOrientation(Orientation.HORIZONTAL);
        centerSplit.setDividerPositions(0.50);

        setCenter(centerSplit);

        // --- Footer ---
        Label footerLabel = new Label(AppMetadata.VENDOR_LINE);
        footerLabel.setStyle("-fx-text-fill: #3d5c4a; -fx-font-size: 11px;");

        HBox footer = new HBox(footerLabel);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(4, 12, 4, 12));
        footer.getStyleClass().add("status-bar");
        setBottom(footer);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Key bindings
    // ══════════════════════════════════════════════════════════════════════════

    public void setupKeyBindings(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.F1) {
                rightTabPane.getSelectionModel().select(assistantTab);
                event.consume();
            } else if (event.getCode() == KeyCode.F2) {
                rightTabPane.getSelectionModel().select(challengesTab);
                event.consume();
            } else if (event.getCode() == KeyCode.F5) {
                runCode();
                event.consume();
            } else if (event.getCode() == KeyCode.F6) {
                stepCode();
                event.consume();
            } else if (event.getCode() == KeyCode.F7) {
                stepNext();
                event.consume();
            } else if (event.getCode() == KeyCode.F8) {
                stopExecution();
                event.consume();
            } else if (new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN).match(event)) {
                newFile();
                event.consume();
            } else if (new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN).match(event)) {
                openFile();
                event.consume();
            } else if (new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN).match(event)) {
                saveFileAs();
                event.consume();
            } else if (new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN).match(event)) {
                saveFile();
                event.consume();
            } else if (new KeyCodeCombination(KeyCode.I, KeyCombination.CONTROL_DOWN).match(event)) {
                formatCode();
                event.consume();
            }
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    // File operations
    // ══════════════════════════════════════════════════════════════════════════

    private void newFile() {
        resetExecution();
        currentFile = null;
        editorController.newFile("novo.alg", editorController.getSyntax());
        editorPane.refresh();
        updateHeaderLabels();
    }

    private void openFile() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Abrir arquivo");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Algoritmos", "*.alg", "*.ptg"),
                new FileChooser.ExtensionFilter("Todos os arquivos", "*.*")
        );
        if (currentFile != null && currentFile.getParentFile() != null) {
            fc.setInitialDirectory(currentFile.getParentFile());
        }
        Stage stage = (Stage) getScene().getWindow();
        File file = fc.showOpenDialog(stage);
        if (file == null) return;

        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            resetExecution();
            currentFile = file;
            editorController.setFileName(file.getName());
            editorPane.setSourceCode(content);
            editorController.setSourceCode(content);
            updateHeaderLabels();
            consolePane.clear();
        } catch (IOException ex) {
            showError("Erro ao abrir", "Nao foi possivel abrir o arquivo:\n" + ex.getMessage());
        }
    }

    private void saveFile() {
        if (currentFile != null) {
            writeToFile(currentFile);
        } else {
            saveFileAs();
        }
    }

    private void saveFileAs() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Salvar como");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Algoritmo (.alg)", "*.alg"),
                new FileChooser.ExtensionFilter("Portugol", "*.ptg"),
                new FileChooser.ExtensionFilter("Todos os arquivos", "*.*")
        );
        String currentName = editorController.getFileName();
        fc.setInitialFileName(currentName);
        if (currentFile != null && currentFile.getParentFile() != null) {
            fc.setInitialDirectory(currentFile.getParentFile());
        }
        Stage stage = (Stage) getScene().getWindow();
        File file = fc.showSaveDialog(stage);
        if (file == null) return;

        currentFile = file;
        editorController.setFileName(file.getName());
        writeToFile(file);
        updateHeaderLabels();
    }

    private void writeToFile(File file) {
        try {
            String source = editorPane.getSourceCode();
            Files.writeString(file.toPath(), source, StandardCharsets.UTF_8);
            editorController.setSourceCode(source);
            consolePane.clear();
            appendToConsole("[salvo] " + file.getName());
        } catch (IOException ex) {
            showError("Erro ao salvar", "Nao foi possivel salvar o arquivo:\n" + ex.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Code formatting
    // ══════════════════════════════════════════════════════════════════════════

    private void formatCode() {
        String source = editorPane.getSourceCode();
        String formatted = PortugolFormatter.format(source);
        editorPane.setSourceCode(formatted);
        appendToConsole("[info] Codigo formatado (Ctrl+I)");
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Execution
    // ══════════════════════════════════════════════════════════════════════════

    private void runCode() {
        String source = editorPane.getSourceCode();
        editorController.setSourceCode(source);
        consolePane.clear();
        editorPane.clearHighlight();

        executionController.run(source, editorController.getSyntax(), config);
        updateStatusLabel();
        startPolling();
    }

    private void stepCode() {
        DebugController.State current = executionController.getDebugController().getState();

        if (current == DebugController.State.IDLE || current == DebugController.State.FINISHED) {
            String source = editorPane.getSourceCode();
            editorController.setSourceCode(source);
            consolePane.clear();
            editorPane.clearHighlight();
        }

        String source = editorPane.getSourceCode();
        executionController.step(source, editorController.getSyntax(), config);
        updateStatusLabel();
        rightTabPane.getSelectionModel().select(variablesTab);
        startPolling();
    }

    private void stepNext() {
        DebugController.State state = executionController.getDebugController().getState();
        if (state == DebugController.State.PAUSED) {
            executionController.stepOver();
            updateStatusLabel();
        } else if (state == DebugController.State.IDLE || state == DebugController.State.FINISHED) {
            stepCode();
        }
    }

    private void stopExecution() {
        executionController.stop();
        stopPolling();
        editorPane.clearHighlight();
        updateStatusLabel();
    }

    private void startPolling() {
        stopPolling();

        pollingTimeline = new Timeline(new KeyFrame(Duration.millis(100), e -> {
            consolePane.updateOutput();
            variablesPane.updateVariablesWithScope(executionController.getVariablesWithScope());
            updateStatusLabel();

            if (executionController.isWaitingForInput()) {
                consolePane.showInputField();
            } else {
                consolePane.hideInputField();
            }

            DebugController.State state = executionController.getDebugController().getState();

            if (state == DebugController.State.PAUSED) {
                int line = executionController.getCurrentLine();
                if (line > 0) {
                    editorPane.highlightLine(line);
                }
            }

            if (state == DebugController.State.FINISHED || state == DebugController.State.IDLE) {
                consolePane.hideInputField();
                consolePane.updateOutput();
                variablesPane.updateVariablesWithScope(executionController.getVariablesWithScope());
                editorPane.clearHighlight();
                updateStatusLabel();
                stopPolling();

                challengeController.maybeValidateAfterSuccessfulRun(
                        editorController.getFileName(),
                        editorController.getSourceCode(),
                        config.getTimeout(),
                        executionController::appendConsoleLine,
                        () -> challengesPane.refresh()
                );
                consolePane.updateOutput();

                String err = executionController.getErrorMessage();
                if (err != null) {
                    int errLine = executionController.getDebugController().getLastErrorLine();
                    if (errLine > 0) {
                        editorPane.highlightLine(errLine);
                    }
                }
            }
        }));
        pollingTimeline.setCycleCount(Timeline.INDEFINITE);
        pollingTimeline.play();
    }

    private void stopPolling() {
        if (pollingTimeline != null) {
            pollingTimeline.stop();
            pollingTimeline = null;
        }
    }

    private void resetExecution() {
        executionController.stop();
        stopPolling();
        consolePane.clear();
        variablesPane.clear();
        editorPane.clearHighlight();
        updateStatusLabel();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Flowchart
    // ══════════════════════════════════════════════════════════════════════════

    private void showFlowchartDialog() {
        String source = editorPane.getSourceCode();
        String flowchart = FlowchartGenerator.generate(source, editorController.getSyntax());

        TextArea flowArea = new TextArea(flowchart);
        flowArea.setEditable(false);
        flowArea.setWrapText(false);
        flowArea.getStyleClass().add("console-area");
        flowArea.setStyle("-fx-font-family: 'JetBrains Mono', 'Consolas', monospace; -fx-font-size: 13px;");
        flowArea.setPrefSize(600, 500);

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Fluxograma (F3)");
        dialog.setHeaderText("Fluxograma do algoritmo");
        dialog.getDialogPane().setContent(flowArea);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setStyle("-fx-background-color: #0a0f0d;");
        dialog.showAndWait();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI helpers
    // ══════════════════════════════════════════════════════════════════════════

    private void updateHeaderLabels() {
        String name = editorController.getFileName();
        if (currentFile != null) {
            name = currentFile.getName();
        }
        fileNameLabel.setText(name);
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        statusLabel.setText(executionController.getStateLabel());
        updateStatusStyle();
    }

    private void updateStatusStyle() {
        String text = statusLabel.getText();
        String color;
        String bgColor;
        boolean active;

        if (text.contains("Executando")) {
            color = "#39ff66"; bgColor = "rgba(57,255,102,0.12)"; active = true;
        } else if (text.contains("Aguardando")) {
            color = "#ffc866"; bgColor = "rgba(255,200,102,0.12)"; active = true;
        } else if (text.contains("Pausado")) {
            color = "#7ae9ff"; bgColor = "rgba(122,233,255,0.12)"; active = true;
        } else if (text.contains("Erro")) {
            color = "#ff5a5a"; bgColor = "rgba(255,90,90,0.12)"; active = true;
        } else if (text.contains("Finalizado")) {
            color = "#5dff9a"; bgColor = "rgba(93,255,154,0.08)"; active = true;
        } else {
            active = false; color = "transparent"; bgColor = "transparent";
        }

        if (active) {
            statusLabel.setVisible(true);
            statusLabel.setManaged(true);
            statusLabel.setStyle(
                    "-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: bold; "
                    + "-fx-padding: 3 20; -fx-background-color: " + bgColor + "; "
                    + "-fx-background-radius: 4; -fx-border-color: " + color + "; "
                    + "-fx-border-radius: 4; -fx-border-width: 1;");
        } else {
            statusLabel.setVisible(false);
            statusLabel.setManaged(false);
        }
    }

    private void appendToConsole(String msg) {
        executionController.appendConsoleLine(msg);
        consolePane.updateOutput();
    }

    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Menu bar
    // ══════════════════════════════════════════════════════════════════════════

    private MenuBar buildMenuBar() {
        // --- Arquivo ---
        MenuItem novoItem = new MenuItem("Novo");
        novoItem.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN));
        novoItem.setOnAction(e -> newFile());

        MenuItem abrirItem = new MenuItem("Abrir...");
        abrirItem.setAccelerator(new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN));
        abrirItem.setOnAction(e -> openFile());

        MenuItem salvarItem = new MenuItem("Salvar");
        salvarItem.setAccelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN));
        salvarItem.setOnAction(e -> saveFile());

        MenuItem salvarComoItem = new MenuItem("Salvar como...");
        salvarComoItem.setAccelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN));
        salvarComoItem.setOnAction(e -> saveFileAs());

        MenuItem sairItem = new MenuItem("Sair");
        sairItem.setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.CONTROL_DOWN));
        sairItem.setOnAction(e -> {
            javafx.application.Platform.exit();
            System.exit(0);
        });

        Menu arquivoMenu = new Menu("Arquivo");
        arquivoMenu.getItems().addAll(novoItem, abrirItem, new SeparatorMenuItem(),
                salvarItem, salvarComoItem, new SeparatorMenuItem(), sairItem);

        // --- Editar ---
        MenuItem desfazerItem = new MenuItem("Desfazer");
        desfazerItem.setAccelerator(new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN));
        desfazerItem.setOnAction(e -> editorPane.getCodeArea().undo());

        MenuItem refazerItem = new MenuItem("Refazer");
        refazerItem.setAccelerator(new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN));
        refazerItem.setOnAction(e -> editorPane.getCodeArea().redo());

        MenuItem copiarItem = new MenuItem("Copiar");
        copiarItem.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        copiarItem.setOnAction(e -> editorPane.getCodeArea().copy());

        MenuItem colarItem = new MenuItem("Colar");
        colarItem.setAccelerator(new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN));
        colarItem.setOnAction(e -> editorPane.getCodeArea().paste());

        MenuItem recortarItem = new MenuItem("Recortar");
        recortarItem.setAccelerator(new KeyCodeCombination(KeyCode.X, KeyCombination.CONTROL_DOWN));
        recortarItem.setOnAction(e -> editorPane.getCodeArea().cut());

        MenuItem selecionarItem = new MenuItem("Selecionar tudo");
        selecionarItem.setAccelerator(new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN));
        selecionarItem.setOnAction(e -> editorPane.getCodeArea().selectAll());

        MenuItem indentarItem = new MenuItem("Formatar codigo");
        indentarItem.setAccelerator(new KeyCodeCombination(KeyCode.I, KeyCombination.CONTROL_DOWN));
        indentarItem.setOnAction(e -> formatCode());

        Menu editarMenu = new Menu("Editar");
        editarMenu.getItems().addAll(desfazerItem, refazerItem, new SeparatorMenuItem(),
                copiarItem, colarItem, recortarItem, new SeparatorMenuItem(),
                selecionarItem, new SeparatorMenuItem(), indentarItem);

        // --- Executar ---
        MenuItem executarItem = new MenuItem("Executar");
        executarItem.setAccelerator(new KeyCodeCombination(KeyCode.F5));
        executarItem.setOnAction(e -> runCode());

        MenuItem passoItem = new MenuItem("Passo a passo (Debug)");
        passoItem.setAccelerator(new KeyCodeCombination(KeyCode.F6));
        passoItem.setOnAction(e -> stepCode());

        MenuItem avancarItem = new MenuItem("Proximo passo");
        avancarItem.setAccelerator(new KeyCodeCombination(KeyCode.F7));
        avancarItem.setOnAction(e -> stepNext());

        MenuItem pararItem = new MenuItem("Parar");
        pararItem.setAccelerator(new KeyCodeCombination(KeyCode.F8));
        pararItem.setOnAction(e -> stopExecution());

        MenuItem limparItem = new MenuItem("Limpar saida");
        limparItem.setOnAction(e -> consolePane.clearOutput());

        Menu executarMenu = new Menu("Executar");
        executarMenu.getItems().addAll(executarItem, new SeparatorMenuItem(),
                passoItem, avancarItem, new SeparatorMenuItem(), pararItem,
                new SeparatorMenuItem(), limparItem);

        // --- Exibir ---
        MenuItem assistenteItem = new MenuItem("Assistente");
        assistenteItem.setAccelerator(new KeyCodeCombination(KeyCode.F1));
        assistenteItem.setOnAction(e -> rightTabPane.getSelectionModel().select(assistantTab));

        MenuItem desafiosItem = new MenuItem("Desafios");
        desafiosItem.setAccelerator(new KeyCodeCombination(KeyCode.F2));
        desafiosItem.setOnAction(e -> rightTabPane.getSelectionModel().select(challengesTab));

        MenuItem variaveisItem = new MenuItem("Variaveis");
        variaveisItem.setOnAction(e -> rightTabPane.getSelectionModel().select(variablesTab));

        Menu exibirMenu = new Menu("Exibir");
        exibirMenu.getItems().addAll(variaveisItem, assistenteItem, desafiosItem);

        // --- Ajuda ---
        MenuItem sobreItem = new MenuItem("Sobre");
        sobreItem.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sobre DFCODELAB");
            alert.setHeaderText("DFCODELAB v" + AppMetadata.version());
            alert.setContentText(AppMetadata.VENDOR_LINE
                    + "\n\nIDE educacional para aprendizado de logica de programacao.");
            alert.showAndWait();
        });

        MenuItem atalhosItem = new MenuItem("Atalhos de teclado");
        atalhosItem.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Atalhos de teclado");
            alert.setHeaderText("Atalhos disponiveis");
            alert.setContentText(
                    "Arquivo:\n"
                    + "  Ctrl+N       Novo arquivo\n"
                    + "  Ctrl+O       Abrir arquivo\n"
                    + "  Ctrl+S       Salvar\n"
                    + "  Ctrl+Shift+S Salvar como\n"
                    + "  Ctrl+Q       Sair\n\n"
                    + "Editar:\n"
                    + "  Ctrl+Z       Desfazer\n"
                    + "  Ctrl+Y       Refazer\n"
                    + "  Ctrl+C/V/X   Copiar/Colar/Recortar\n"
                    + "  Ctrl+A       Selecionar tudo\n"
                    + "  Ctrl+I       Formatar/Identar codigo\n\n"
                    + "Executar:\n"
                    + "  F5           Executar\n"
                    + "  F6           Debug (passo a passo)\n"
                    + "  F7           Proximo passo\n"
                    + "  F8           Parar\n\n"
                    + "Exibir:\n"
                    + "  F1           Assistente\n"
                    + "  F2           Desafios");
            alert.showAndWait();
        });

        Menu ajudaMenu = new Menu("Ajuda");
        ajudaMenu.getItems().addAll(atalhosItem, new SeparatorMenuItem(), sobreItem);

        return new MenuBar(arquivoMenu, editarMenu, executarMenu, exibirMenu, ajudaMenu);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Accessors
    // ══════════════════════════════════════════════════════════════════════════

    public EditorPane getEditorPane() { return editorPane; }
    public ConsolePane getConsolePane() { return consolePane; }
    public ChallengesPane getChallengesPane() { return challengesPane; }
    public VariablesPane getVariablesPane() { return variablesPane; }
    public AssistantPane getAssistantPane() { return assistantPane; }
}
