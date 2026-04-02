package br.com.dfcodelab.fx;

import br.com.dfcodelab.lang.interpreter.DebugController;
import br.com.dfcodelab.lang.types.PortugolType;
import br.com.dfcodelab.lang.types.PortugolValue;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Map;

public class VariablesPane extends VBox {

    private final TableView<VariableRow> tableView;
    private final ObservableList<VariableRow> data;

    public VariablesPane() {
        getStyleClass().add("variables-pane");
        setSpacing(4);
        setPadding(new Insets(6));

        Label title = new Label("Variaveis");
        title.getStyleClass().add("pane-title");

        tableView = new TableView<>();
        data = FXCollections.observableArrayList();
        tableView.setItems(data);
        tableView.setPlaceholder(new Label("Nenhuma variavel"));
        tableView.getStyleClass().add("variable-table");
        VBox.setVgrow(tableView, Priority.ALWAYS);

        TableColumn<VariableRow, String> scopeCol = new TableColumn<>("Escopo");
        scopeCol.setCellValueFactory(cell -> cell.getValue().scopeProperty());
        scopeCol.setMinWidth(65);
        scopeCol.setMaxWidth(80);

        TableColumn<VariableRow, String> nameCol = new TableColumn<>("Nome");
        nameCol.setCellValueFactory(cell -> cell.getValue().nameProperty());
        nameCol.setMinWidth(80);

        TableColumn<VariableRow, String> typeCol = new TableColumn<>("Tipo");
        typeCol.setCellValueFactory(cell -> cell.getValue().typeProperty());
        typeCol.setMinWidth(70);
        typeCol.setMaxWidth(100);

        TableColumn<VariableRow, String> valueCol = new TableColumn<>("Valor");
        valueCol.setCellValueFactory(cell -> cell.getValue().valueProperty());
        valueCol.setMinWidth(80);

        tableView.getColumns().add(scopeCol);
        tableView.getColumns().add(nameCol);
        tableView.getColumns().add(typeCol);
        tableView.getColumns().add(valueCol);

        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        getChildren().addAll(title, tableView);
    }

    public void clear() {
        data.clear();
    }

    public void updateVariables(Map<String, PortugolValue> variables) {
        data.clear();
        if (variables == null) return;
        for (Map.Entry<String, PortugolValue> entry : variables.entrySet()) {
            data.add(new VariableRow("GLOBAL", entry.getKey(),
                    entry.getValue().type().displayName(), formatValue(entry.getValue())));
        }
    }

    public void updateVariablesWithScope(Map<String, DebugController.ScopedVariable> variables) {
        data.clear();
        if (variables == null) return;
        for (Map.Entry<String, DebugController.ScopedVariable> entry : variables.entrySet()) {
            DebugController.ScopedVariable sv = entry.getValue();
            data.add(new VariableRow(sv.scope(), entry.getKey(),
                    sv.value().type().displayName(), formatValue(sv.value())));
        }
    }

    private String formatValue(PortugolValue pv) {
        if (pv.type() == PortugolType.LOGICO) {
            return pv.asLogico() ? "verdadeiro" : "falso";
        }
        if (pv.type() == PortugolType.CARACTERE) {
            return "\"" + pv.asCaractere() + "\"";
        }
        return pv.toString();
    }

    public static class VariableRow {
        private final SimpleStringProperty scope;
        private final SimpleStringProperty name;
        private final SimpleStringProperty type;
        private final SimpleStringProperty value;

        public VariableRow(String scope, String name, String type, String value) {
            this.scope = new SimpleStringProperty(scope);
            this.name = new SimpleStringProperty(name);
            this.type = new SimpleStringProperty(type);
            this.value = new SimpleStringProperty(value);
        }

        public SimpleStringProperty scopeProperty() { return scope; }
        public SimpleStringProperty nameProperty() { return name; }
        public SimpleStringProperty typeProperty() { return type; }
        public SimpleStringProperty valueProperty() { return value; }
    }
}
