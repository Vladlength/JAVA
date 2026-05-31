package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.model.*;
import by.bsuir.edu.common.request.*;
import by.bsuir.edu.common.response.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;

public class UsersTab {
    public VBox build() {
        Label title = UiHelper.pageTitle("Управление пользователями");
        Label subtitle = new Label("Создание учётных записей (только для администраторов)");
        subtitle.setStyle("-fx-text-fill:#64748b;");

        TextField loginField = new TextField(); loginField.setPromptText("Логин"); loginField.setMaxWidth(260);
        PasswordField passField = new PasswordField(); passField.setPromptText("Пароль"); passField.setMaxWidth(260);
        PasswordField passConfirm = new PasswordField(); passConfirm.setPromptText("Повторите пароль"); passConfirm.setMaxWidth(260);
        ComboBox<String> roleCb = new ComboBox<>();
        roleCb.getItems().addAll("TEACHER","STUDENT","ADMIN"); roleCb.setValue("TEACHER"); roleCb.setMaxWidth(260);
        TextField stuIdField = new TextField(); stuIdField.setPromptText("ID учащегося (только для STUDENT)"); stuIdField.setMaxWidth(260);

        Label errorLabel = new Label(); errorLabel.setStyle("-fx-text-fill:#dc2626;"); errorLabel.setVisible(false);
        Button btnCreate = UiHelper.successBtn("Создать пользователя");
        btnCreate.setOnAction(e -> {
            String login = loginField.getText().trim();
            String pass  = passField.getText();
            String conf  = passConfirm.getText();
            String role  = roleCb.getValue();
            if (login.isEmpty()||pass.isEmpty()){ errorLabel.setText("Заполните логин и пароль"); errorLabel.setVisible(true); return; }
            if (!pass.equals(conf)){ errorLabel.setText("Пароли не совпадают"); errorLabel.setVisible(true); return; }
            errorLabel.setVisible(false); btnCreate.setDisable(true);
            Integer stuId = null;
            if ("STUDENT".equals(role) && !stuIdField.getText().trim().isEmpty()) {
                try { stuId = Integer.parseInt(stuIdField.getText().trim()); } catch (NumberFormatException ignored) {}
            }
            final Integer sid = stuId;
            UiHelper.runAsync(() -> {
                try {
                    Response r = AppState.getInstance().getConnection().send(
                        new CreateUserRequest(login, pass, Role.valueOf(role), sid));
                    Platform.runLater(() -> {
                        btnCreate.setDisable(false);
                        if (r.isSuccess()) { UiHelper.showInfo("Успех","Пользователь «"+login+"» создан"); loginField.clear(); passField.clear(); passConfirm.clear(); }
                        else { errorLabel.setText(r.getMessage()); errorLabel.setVisible(true); }
                    });
                } catch (Exception ex) { Platform.runLater(() -> { btnCreate.setDisable(false); UiHelper.showError("Ошибка сети", ex.getMessage()); }); }
            });
        });

        GridPane form = new GridPane(); form.setHgap(12); form.setVgap(12); form.setPadding(new Insets(8,0,0,0));
        form.addRow(0, new Label("Логин:"),   loginField);
        form.addRow(1, new Label("Пароль:"),  passField);
        form.addRow(2, new Label("Повтор:"),  passConfirm);
        form.addRow(3, new Label("Роль:"),    roleCb);
        form.addRow(4, new Label("ID студ.:"),stuIdField);
        form.addRow(5, errorLabel, btnCreate);

        VBox infoBox = new VBox(6);
        infoBox.setStyle("-fx-background-color:#eff6ff;-fx-background-radius:6;-fx-padding:14;-fx-border-color:#bfdbfe;-fx-border-radius:6;");
        infoBox.setMaxWidth(460);
        Label it = new Label("Роли:"); it.setStyle("-fx-font-weight:bold;-fx-text-fill:#1d4ed8;");
        Label iAdmin = new Label("• ADMIN — полный доступ ко всем функциям");
        Label iTeacher = new Label("• TEACHER — журнал оценок, посещаемость, уведомления");
        Label iStudent = new Label("• STUDENT — просмотр своих оценок, расписания, уведомлений");
        for (Label l : new Label[]{iAdmin,iTeacher,iStudent}) l.setStyle("-fx-text-fill:#334155;-fx-font-size:12px;");
        infoBox.getChildren().addAll(it, iAdmin, iTeacher, iStudent);

        VBox card = UiHelper.card(title, subtitle, new Separator(), form, new Separator(), infoBox);
        return new VBox(card);
    }
}
