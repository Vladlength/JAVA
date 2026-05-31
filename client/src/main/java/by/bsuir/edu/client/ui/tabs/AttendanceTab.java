package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.model.Attendance;
import by.bsuir.edu.common.request.*;
import by.bsuir.edu.common.response.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import java.time.LocalDate;
import java.util.List;

public class AttendanceTab {
    private final TableView<Attendance> table = new TableView<>();
    private final ObservableList<Attendance> data = FXCollections.observableArrayList();
    private final Label statusLabel = new Label();

    public VBox build() {
        HBox header = UiHelper.toolbar(UiHelper.pageTitle("Посещаемость"), UiHelper.hSpacer(), buildFilter());
        setupTable();
        HBox toolbar;
        if (!AppState.getInstance().isStudent()) {
            Button btnMark = UiHelper.primaryBtn("+ Отметить посещаемость");
            btnMark.setOnAction(e -> openMarkDialog());
            toolbar = UiHelper.toolbar(btnMark, UiHelper.hSpacer(), statusLabel);
        } else {
            toolbar = UiHelper.toolbar(UiHelper.hSpacer(), statusLabel);
        }
        statusLabel.setStyle("-fx-text-fill:#64748b;-fx-font-size:12px;");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = UiHelper.card(header, toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox root = new VBox(card);
        VBox.setVgrow(root, Priority.ALWAYS);
        loadMyAttendance();
        return root;
    }

    private HBox buildFilter() {
        TextField stuField = new TextField(); stuField.setPromptText("ID учащегося"); stuField.setPrefWidth(120);
        Button btnLoad = UiHelper.primaryBtn("Загрузить");
        btnLoad.setOnAction(e -> {
            try { loadAttendance(Integer.parseInt(stuField.getText().trim()), null); }
            catch (NumberFormatException ex) { UiHelper.showError("Ошибка","Введите числовой ID"); }
        });
        return UiHelper.toolbar(new Label("Учащийся ID:"), stuField, btnLoad);
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        table.setItems(data);
        table.setPlaceholder(new Label("Нет данных. Загрузите посещаемость."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Attendance,String> cStu  = new TableColumn<>("Учащийся");
        cStu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        TableColumn<Attendance,String> cSubj = new TableColumn<>("Предмет");
        cSubj.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));
        TableColumn<Attendance,String> cDate = new TableColumn<>("Дата");
        cDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
        cDate.setMaxWidth(110);
        TableColumn<Attendance,String> cStatus = new TableColumn<>("Статус");
        cStatus.setCellValueFactory(c -> new SimpleStringProperty(translateStatus(c.getValue().getStatus())));
        cStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty||s==null){setText(null);setStyle("");return;}
                setText(s);
                setStyle(s.contains("Присутств")?"-fx-text-fill:#16a34a;":
                         s.contains("Опоздал")?"-fx-text-fill:#d97706;":"-fx-text-fill:#dc2626;");
            }
        });
        cStatus.setMaxWidth(120);
        table.getColumns().addAll(cStu, cSubj, cDate, cStatus);
    }

    private String translateStatus(String s) {
        return switch (s == null ? "" : s) {
            case "PRESENT" -> "Присутствовал"; case "ABSENT" -> "Отсутствовал";
            case "LATE"    -> "Опоздал";       case "EXCUSED"-> "Уважительная";
            default -> s;
        };
    }

    private void loadMyAttendance() {
        if (AppState.getInstance().isStudent()) {
            Integer stuId = AppState.getInstance().getAuthData().getStudentId();
            if (stuId != null) loadAttendance(stuId, null);
        }
    }

    private void loadAttendance(int studentId, Integer subjectId) {
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetAttendanceRequest(studentId, subjectId));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(a -> { if (a instanceof Attendance at) data.add(at); });
                        long present = data.stream().filter(a -> "PRESENT".equals(a.getStatus())||"LATE".equals(a.getStatus())).count();
                        double pct = data.isEmpty() ? 0 : 100.0 * present / data.size();
                        setStatus("Занятий: "+data.size()+"  |  Посещаемость: "+String.format("%.0f%%", pct));
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }

    private void openMarkDialog() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Отметить посещаемость"); dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField stuId = new TextField(); stuId.setPromptText("ID учащегося");
        TextField subjId = new TextField(); subjId.setPromptText("ID предмета");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        ComboBox<String> statusCb = new ComboBox<>();
        statusCb.getItems().addAll("PRESENT","ABSENT","LATE","EXCUSED"); statusCb.setValue("PRESENT");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("ID учащегося:"), stuId);
        grid.addRow(1, new Label("ID предмета:"), subjId);
        grid.addRow(2, new Label("Дата:"), datePicker);
        grid.addRow(3, new Label("Статус:"), statusCb);
        dlg.getDialogPane().setContent(grid);
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int sid = Integer.parseInt(stuId.getText().trim());
                    int subj = Integer.parseInt(subjId.getText().trim());
                    UiHelper.runAsync(() -> {
                        try {
                            Response r = AppState.getInstance().getConnection().send(
                                new MarkAttendanceRequest(sid, subj, datePicker.getValue(), statusCb.getValue()));
                            Platform.runLater(() -> {
                                if (r.isSuccess()) { UiHelper.showInfo("Успех","Посещаемость отмечена"); loadAttendance(sid, null); }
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

    private void setStatus(String s) { Platform.runLater(() -> statusLabel.setText(s)); }
}
