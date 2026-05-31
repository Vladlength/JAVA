package by.bsuir.edu.client.ui;
import by.bsuir.edu.client.net.ServerConnection;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.common.dto.AuthData;
import by.bsuir.edu.common.request.LoginRequest;
import by.bsuir.edu.common.response.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class LoginScene {
    private final Stage stage;
    private TextField loginField;
    private PasswordField passField;
    private Label errorLabel;
    private Button loginBtn;

    public LoginScene(Stage stage) { this.stage = stage; }

    public Scene build() {
        // Header
        Text title = new Text("🎓 Образовательный портал");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setFill(Color.web("#1e3a5f"));
        Text subtitle = new Text("Система учёта успеваемости БГУИР");
        subtitle.setFont(Font.font("Arial", 13));
        subtitle.setFill(Color.web("#64748b"));
        VBox header = new VBox(4, title, subtitle);
        header.setAlignment(Pos.CENTER);

        // Form
        Label lLogin = new Label("Логин:");
        loginField = new TextField();
        loginField.setPromptText("Введите логин");
        loginField.setPrefWidth(280);

        Label lPass = new Label("Пароль:");
        passField = new PasswordField();
        passField.setPromptText("Введите пароль");
        passField.setPrefWidth(280);

        errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill:#dc2626;-fx-font-size:12px;");
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(280);

        loginBtn = new Button("Войти");
        loginBtn.setPrefWidth(280);
        loginBtn.setStyle("-fx-background-color:#1e3a5f;-fx-text-fill:white;-fx-font-weight:bold;-fx-font-size:14px;-fx-background-radius:6;-fx-cursor:hand;");

        loginBtn.setOnAction(e -> doLogin());
        passField.setOnAction(e -> doLogin());
        loginField.setOnAction(e -> passField.requestFocus());

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.add(lLogin, 0, 0); form.add(loginField, 0, 1);
        form.add(lPass,  0, 2); form.add(passField,  0, 3);
        form.add(errorLabel, 0, 4);
        form.add(loginBtn, 0, 5);

        VBox card = new VBox(20, header, form);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setStyle("-fx-background-color:white;-fx-background-radius:12;-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.15),15,0,0,4);");
        card.setMaxWidth(360);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color:#f1f5f9;");

        Scene scene = new Scene(root, 500, 480);
        return scene;
    }

    private void doLogin() {
        String login = loginField.getText().trim();
        String pass  = passField.getText();
        if (login.isEmpty() || pass.isEmpty()) {
            showError("Введите логин и пароль");
            return;
        }
        loginBtn.setDisable(true);
        errorLabel.setVisible(false);

        Thread t = new Thread(() -> {
            try {
                ServerConnection conn = new ServerConnection();
                Response resp = conn.send(new LoginRequest(login, pass));
                Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    if (resp instanceof DataResponse<?> dr && dr.getData() instanceof AuthData auth) {
                        AppState.getInstance().setAuthData(auth);
                        AppState.getInstance().setConnection(conn);
                        openMain();
                    } else {
                        showError(resp.getMessage());
                        try { conn.close(); } catch (Exception ignored) {}
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    loginBtn.setDisable(false);
                    showError("Не удалось подключиться к серверу: " + e.getMessage());
                });
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void openMain() {
        stage.setTitle("Образовательный портал — " + AppState.getInstance().getAuthData().getLogin());
        MainScene main = new MainScene(stage);
        stage.setScene(main.build());
        stage.setWidth(1100); stage.setHeight(720);
        stage.centerOnScreen();
    }
}
