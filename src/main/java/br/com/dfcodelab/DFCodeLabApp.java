package br.com.dfcodelab;

import br.com.dfcodelab.config.ConfigManager;
import br.com.dfcodelab.controller.ChallengeController;
import br.com.dfcodelab.controller.EditorController;
import br.com.dfcodelab.controller.ExecutionController;
import br.com.dfcodelab.fx.MainWindow;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DFCodeLabApp extends Application {

    @Override
    public void start(Stage stage) {
        var configManager = new ConfigManager();
        var editorController = new EditorController();
        var executionController = new ExecutionController();
        var challengeController = new ChallengeController(configManager);

        String defaultSyntax = configManager.getConfig().getSyntax();
        if ("portugol".equalsIgnoreCase(defaultSyntax)) {
            editorController.setSyntax(br.com.dfcodelab.lang.parser.ParserFacade.Syntax.PORTUGOL);
            editorController.newFile("novo.ptg", br.com.dfcodelab.lang.parser.ParserFacade.Syntax.PORTUGOL);
        }

        var mainWindow = new MainWindow(editorController, executionController, challengeController, configManager.getConfig());

        Scene scene = new Scene(mainWindow, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/css/matrix.css").toExternalForm());

        stage.setTitle("DFCODELAB v" + AppMetadata.version());
        stage.setMinWidth(1024);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });
        stage.show();
        mainWindow.setupKeyBindings(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
