package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.model.Notification;
import by.bsuir.edu.common.request.*;
import by.bsuir.edu.common.response.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import java.util.List;

public class NotificationsTab {
    private final TableView<Notification> table = new TableView<>();
    private final ObservableList<Notification> data = FXCollections.observableArrayList();

    public VBox build() {
        HBox header = UiHelper.toolbar(UiHelper.pageTitle("Уведомления"), UiHelper.hSpacer());
        setupTable();
        HBox toolbar;
        if (!AppState.getInstance().isStudent()) {
            Button btnSend = UiHelper.primaryBtn("✉ Отправить уведомление");
            btnSend.setOnAction(e -> openSendDialog());
            toolbar = UiHelper.toolbar(btnSend, UiHelper.hSpacer());
        } else {
            Button btnRefresh = UiHelper.secondaryBtn("Обновить");
            btnRefresh.setOnAction(e -> loadNotifications());
            toolbar = UiHelper.toolbar(btnRefresh, UiHelper.hSpacer());
        }
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = UiHelper.card(header, toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox root = new VBox(card);
        VBox.setVgrow(root, Priority.ALWAYS);
        loadNotifications();
        return root;
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        table.setItems(data);
        table.setPlaceholder(new Label("Нет уведомлений"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Notification,String> cFrom = new TableColumn<>("От");
        cFrom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFromTeacher()));
        cFrom.setMaxWidth(140);
        TableColumn<Notification,String> cMsg = new TableColumn<>("Сообщение");
        cMsg.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMessage()));
        TableColumn<Notification,String> cDate = new TableColumn<>("Дата");
        cDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().toString().substring(0,16) : ""));
        cDate.setMaxWidth(140);
        table.getColumns().addAll(cFrom, cMsg, cDate);
    }

    private void loadNotifications() {
        Integer stuId = AppState.getInstance().getAuthData().getStudentId();
        if (stuId == null && AppState.getInstance().isStudent()) return;
        int id = stuId != null ? stuId : 0;
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetNotificationsRequest(id));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(n -> { if (n instanceof Notification nt) data.add(nt); });
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }

    private void openSendDialog() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Отправить уведомление"); dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField targetField = new TextField(); targetField.setPromptText("ID учащегося (0 = всем)");
        TextArea msgArea = new TextArea(); msgArea.setPromptText("Текст уведомления"); msgArea.setPrefRowCount(4);
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Кому (ID / 0 = всем):"), targetField);
        grid.addRow(1, new Label("Сообщение:"), msgArea);
        dlg.getDialogPane().setContent(grid);
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int target = targetField.getText().trim().isEmpty() ? 0 : Integer.parseInt(targetField.getText().trim());
                    String msg = msgArea.getText().trim();
                    if (msg.isEmpty()) { UiHelper.showError("Ошибка","Введите текст сообщения"); return null; }
                    UiHelper.runAsync(() -> {
                        try {
                            Response r = AppState.getInstance().getConnection().send(new SendNotificationRequest(target, msg));
                            Platform.runLater(() -> {
                                if (r.isSuccess()) UiHelper.showInfo("Успех","Уведомление отправлено");
                                else UiHelper.showError("Ошибка", r.getMessage());
                            });
                        } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка", e.getMessage())); }
                    });
                } catch (NumberFormatException ex) { UiHelper.showError("Ошибка","Неверный ID"); }
            }
            return null;
        });
        dlg.showAndWait();
    }
}
