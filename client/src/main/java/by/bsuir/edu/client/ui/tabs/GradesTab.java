package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.model.*;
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

public class GradesTab {
    private final TableView<Grade> table = new TableView<>();
    private final ObservableList<Grade> data = FXCollections.observableArrayList();
    private final Label statusLabel = new Label();

    public VBox build() {
        HBox header = UiHelper.toolbar(UiHelper.pageTitle("Журнал оценок"), UiHelper.hSpacer(), buildFilter());
        setupTable();
        HBox toolbar;
        if (AppState.getInstance().isTeacher() || AppState.getInstance().isAdmin()) {
            Button btnAdd = UiHelper.primaryBtn("+ Выставить оценку");
            btnAdd.setOnAction(e -> openAddGradeDialog());
            toolbar = UiHelper.toolbar(btnAdd, UiHelper.hSpacer(), statusLabel);
        } else {
            toolbar = UiHelper.toolbar(UiHelper.hSpacer(), statusLabel);
        }
        statusLabel.setStyle("-fx-text-fill:#64748b;-fx-font-size:12px;");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = UiHelper.card(header, toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox root = new VBox(card);
        VBox.setVgrow(root, Priority.ALWAYS);
        loadMyGrades();
        return root;
    }

    private HBox buildFilter() {
        TextField stuField = new TextField(); stuField.setPromptText("ID учащегося"); stuField.setPrefWidth(120);
        Button btnLoad = UiHelper.primaryBtn("Загрузить");
        btnLoad.setOnAction(e -> {
            try { loadGrades(Integer.parseInt(stuField.getText().trim()), null); }
            catch (NumberFormatException ex) { UiHelper.showError("Ошибка","Введите числовой ID"); }
        });
        return UiHelper.toolbar(new Label("Учащийся ID:"), stuField, btnLoad);
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        table.setItems(data);
        table.setPlaceholder(new Label("Нет данных. Загрузите оценки."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Grade,String> cStu  = new TableColumn<>("Учащийся");
        cStu.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));

        TableColumn<Grade,String> cSubj = new TableColumn<>("Предмет");
        cSubj.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));

        TableColumn<Grade,String> cVal  = new TableColumn<>("Оценка");
        cVal.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getValue())));
        cVal.setMaxWidth(70);
        cVal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty||s==null){setText(null);setStyle("");return;}
                setText(s);
                int v = Integer.parseInt(s);
                setStyle(v>=7?"-fx-text-fill:#16a34a;-fx-font-weight:bold;":v>=5?"-fx-text-fill:#d97706;":"-fx-text-fill:#dc2626;");
            }
        });

        TableColumn<Grade,String> cType = new TableColumn<>("Тип");
        cType.setCellValueFactory(c -> new SimpleStringProperty(translateType(c.getValue().getGradeType())));
        cType.setMaxWidth(110);

        TableColumn<Grade,String> cDate = new TableColumn<>("Дата");
        cDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate() != null ? c.getValue().getDate().toString() : ""));
        cDate.setMaxWidth(100);

        TableColumn<Grade,String> cComment = new TableColumn<>("Комментарий");
        cComment.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComment() != null ? c.getValue().getComment() : ""));

        table.getColumns().addAll(cStu, cSubj, cVal, cType, cDate, cComment);
    }

    private String translateType(String t) {
        return switch (t == null ? "" : t) {
            case "CURRENT"  -> "Текущая";
            case "CONTROL"  -> "Контрольная";
            case "EXAM"     -> "Экзамен";
            default -> t;
        };
    }

    private void loadMyGrades() {
        if (AppState.getInstance().isStudent()) {
            Integer stuId = AppState.getInstance().getAuthData().getStudentId();
            if (stuId != null) loadGrades(stuId, null);
        }
    }

    private void loadGrades(int studentId, Integer subjectId) {
        setStatus("Загрузка...");
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetGradesRequest(studentId, subjectId));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(g -> { if (g instanceof Grade gd) data.add(gd); });
                        double avg = data.stream().mapToInt(Grade::getValue).average().orElse(0);
                        setStatus("Оценок: " + data.size() + "  |  Средний балл: " + String.format("%.1f", avg));
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }

    private void openAddGradeDialog() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Выставить оценку"); dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField stuId = new TextField(); stuId.setPromptText("ID учащегося");
        TextField subjId = new TextField(); subjId.setPromptText("ID предмета");
        Spinner<Integer> valSpin = new Spinner<>(1, 10, 7);
        ComboBox<String> typeCb = new ComboBox<>();
        typeCb.getItems().addAll("CURRENT","CONTROL","EXAM"); typeCb.setValue("CURRENT");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField commentField = new TextField(); commentField.setPromptText("Комментарий (необязательно)");

        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("ID учащегося:"), stuId);
        grid.addRow(1, new Label("ID предмета:"), subjId);
        grid.addRow(2, new Label("Оценка (1-10):"), valSpin);
        grid.addRow(3, new Label("Тип:"), typeCb);
        grid.addRow(4, new Label("Дата:"), datePicker);
        grid.addRow(5, new Label("Комментарий:"), commentField);
        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int sid = Integer.parseInt(stuId.getText().trim());
                    int subj = Integer.parseInt(subjId.getText().trim());
                    UiHelper.runAsync(() -> {
                        try {
                            Response r = AppState.getInstance().getConnection().send(
                                new AddGradeRequest(sid, subj, valSpin.getValue(),
                                    typeCb.getValue(), datePicker.getValue(), commentField.getText().trim()));
                            Platform.runLater(() -> {
                                if (r.isSuccess()) { UiHelper.showInfo("Успех","Оценка выставлена"); loadGrades(sid, null); }
                                else UiHelper.showError("Ошибка", r.getMessage());
                            });
                        } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка", e.getMessage())); }
                    });
                } catch (NumberFormatException ex) { UiHelper.showError("Ошибка","Неверный формат ID"); }
            }
            return null;
        });
        dlg.showAndWait();
    }

    private void setStatus(String s) { Platform.runLater(() -> statusLabel.setText(s)); }
}
