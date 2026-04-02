package br.com.dfcodelab.fx;

import br.com.dfcodelab.controller.ExecutionController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

public class ConsolePane extends VBox {

    private final ExecutionController executionController;
    private final TextArea outputArea;
    private final TextField inputField;
    private final VBox inputBox;
    private final Label inputHintLabel;

    public ConsolePane(ExecutionController executionController) {
        this.executionController = executionController;
        getStyleClass().add("console-pane");
        setSpacing(4);
        setPadding(new Insets(6));

        Label title = new Label("Terminal");
        title.getStyleClass().add("pane-title");

        Button clearBtn = new Button("Limpar");
        clearBtn.getStyleClass().add("clear-btn");
        clearBtn.setStyle("-fx-font-size: 10px; -fx-padding: 2 8;");
        clearBtn.setOnAction(e -> clearOutput());

        HBox titleBar = new HBox(8, title, clearBtn);
        titleBar.setAlignment(Pos.CENTER_LEFT);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.getStyleClass().add("console-area");
        VBox.setVgrow(outputArea, Priority.ALWAYS);

        inputHintLabel = new Label("\u2328  Aguardando entrada do usuario...");
        inputHintLabel.setStyle(
                "-fx-text-fill: #ffc866; -fx-font-weight: bold; -fx-font-size: 12px; "
                + "-fx-padding: 4 8; -fx-background-color: rgba(255,200,102,0.08); "
                + "-fx-background-radius: 4; -fx-border-color: rgba(255,200,102,0.25); "
                + "-fx-border-radius: 4;");

        inputField = new TextField();
        inputField.setPromptText("Digite a entrada e pressione Enter...");
        inputField.getStyleClass().add("console-input");
        HBox.setHgrow(inputField, Priority.ALWAYS);

        Label inputLabel = new Label(">");
        inputLabel.getStyleClass().add("console-input-label");
        inputLabel.setStyle("-fx-text-fill: #39ff66; -fx-font-weight: bold; -fx-font-size: 14px;");

        HBox inputRow = new HBox(6, inputLabel, inputField);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        inputBox = new VBox(4, inputHintLabel, inputRow);
        inputBox.setVisible(false);
        inputBox.setManaged(false);

        inputField.setOnAction(e -> {
            String text = inputField.getText();
            executionController.submitInput(text);
            inputField.clear();
            hideInputField();
        });

        getChildren().addAll(titleBar, outputArea, inputBox);
    }

    public void updateOutput() {
        List<String> lines = executionController.getConsoleOutput();
        outputArea.setText(String.join("\n", lines));
        outputArea.setScrollTop(Double.MAX_VALUE);
    }

    public void showInputField() {
        if (inputBox.isVisible()) return;
        inputBox.setVisible(true);
        inputBox.setManaged(true);
        inputField.requestFocus();
    }

    public void hideInputField() {
        inputBox.setVisible(false);
        inputBox.setManaged(false);
    }

    public void clear() {
        outputArea.clear();
        hideInputField();
    }

    public void clearOutput() {
        outputArea.clear();
    }

    public TextField getInputField() {
        return inputField;
    }
}
