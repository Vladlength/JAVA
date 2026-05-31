package by.bsuir.edu.client.ui;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class UiHelper {
    public static Button primaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:#1e3a5f;-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:5;-fx-cursor:hand;-fx-padding:6 14;");
        return b;
    }
    public static Button secondaryBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:#e2e8f0;-fx-text-fill:#334155;-fx-background-radius:5;-fx-cursor:hand;-fx-padding:6 14;");
        return b;
    }
    public static Button dangerBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:#dc2626;-fx-text-fill:white;-fx-background-radius:5;-fx-cursor:hand;-fx-padding:6 14;");
        return b;
    }
    public static Button successBtn(String text) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:5;-fx-cursor:hand;-fx-padding:6 14;");
        return b;
    }
    public static Label pageTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#1e293b;");
        return l;
    }
    public static HBox toolbar(javafx.scene.Node... nodes) {
        HBox hb = new HBox(8); hb.setAlignment(Pos.CENTER_LEFT); hb.getChildren().addAll(nodes);
        return hb;
    }
    public static Region hSpacer() {
        Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r;
    }
    public static void showError(String title, String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
        });
    }
    public static void showInfo(String title, String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
        });
    }
    public static void runAsync(Runnable task) {
        Thread t = new Thread(task); t.setDaemon(true); t.start();
    }
    public static VBox card(javafx.scene.Node... children) {
        VBox v = new VBox(12);
        v.setStyle("-fx-background-color:white;-fx-background-radius:8;-fx-padding:16;-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),8,0,0,2);");
        v.getChildren().addAll(children);
        return v;
    }
}
