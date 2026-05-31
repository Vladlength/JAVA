package by.bsuir.edu.client.app;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.LoginScene;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class EduClientApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Образовательный портал — Вход");
        primaryStage.setMinWidth(460); primaryStage.setMinHeight(460);
        primaryStage.setResizable(false);
        primaryStage.setScene(new LoginScene(primaryStage).build());
        primaryStage.show();
        primaryStage.setOnCloseRequest(e -> {
            AppState.getInstance().logout();
            Platform.exit();
        });
    }
    @Override public void stop() { AppState.getInstance().logout(); }
}
