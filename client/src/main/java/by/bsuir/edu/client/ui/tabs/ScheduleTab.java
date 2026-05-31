package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.model.Schedule;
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

public class ScheduleTab {
    private final TableView<Schedule> table = new TableView<>();
    private final ObservableList<Schedule> data = FXCollections.observableArrayList();

    public VBox build() {
        TextField groupField = new TextField(); groupField.setPromptText("Группа"); groupField.setPrefWidth(150);
        Button btnLoad = UiHelper.primaryBtn("Загрузить расписание");
        btnLoad.setOnAction(e -> loadSchedule(groupField.getText().trim()));
        HBox header = UiHelper.toolbar(UiHelper.pageTitle("Расписание"), UiHelper.hSpacer(),
            new Label("Группа:"), groupField, btnLoad);
        setupTable();
        HBox toolbar;
        if (AppState.getInstance().isAdmin()) {
            Button btnAdd = UiHelper.primaryBtn("+ Добавить занятие");
            btnAdd.setOnAction(e -> openAddDialog());
            toolbar = UiHelper.toolbar(btnAdd, UiHelper.hSpacer());
        } else {
            toolbar = UiHelper.toolbar(UiHelper.hSpacer());
        }
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = UiHelper.card(header, toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox root = new VBox(card);
        VBox.setVgrow(root, Priority.ALWAYS);
        return root;
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        table.setItems(data);
        table.setPlaceholder(new Label("Введите группу и нажмите «Загрузить расписание»"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Schedule,String> cDay  = new TableColumn<>("День");
        cDay.setCellValueFactory(c -> new SimpleStringProperty(translateDay(c.getValue().getDayOfWeek())));
        cDay.setMaxWidth(120);
        TableColumn<Schedule,String> cTime = new TableColumn<>("Время");
        cTime.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTimeSlot()));
        cTime.setMaxWidth(100);
        TableColumn<Schedule,String> cSubj = new TableColumn<>("Предмет");
        cSubj.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSubjectName()));
        TableColumn<Schedule,String> cTeach = new TableColumn<>("Преподаватель");
        cTeach.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTeacherName()));
        TableColumn<Schedule,String> cRoom = new TableColumn<>("Аудитория");
        cRoom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRoom()));
        cRoom.setMaxWidth(100);
        table.getColumns().addAll(cDay, cTime, cSubj, cTeach, cRoom);
    }

    private String translateDay(String d) {
        return switch (d == null ? "" : d) {
            case "MON"->"Понедельник";case "TUE"->"Вторник";case "WED"->"Среда";
            case "THU"->"Четверг";   case "FRI"->"Пятница"; case "SAT"->"Суббота";
            default -> d;
        };
    }

    private void loadSchedule(String group) {
        if (group.isEmpty()) { UiHelper.showError("Ошибка","Введите название группы"); return; }
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetScheduleRequest(group));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(sc -> { if (sc instanceof Schedule s) data.add(s); });
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }

    private void openAddDialog() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Добавить занятие"); dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField grField = new TextField(); grField.setPromptText("Группа");
        TextField subjField = new TextField(); subjField.setPromptText("ID предмета");
        ComboBox<String> dayCb = new ComboBox<>();
        dayCb.getItems().addAll("MON","TUE","WED","THU","FRI","SAT"); dayCb.setValue("MON");
        TextField timeFld = new TextField("09:00–10:35");
        TextField roomFld = new TextField(); roomFld.setPromptText("Аудитория");
        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Группа:"), grField);
        grid.addRow(1, new Label("ID предмета:"), subjField);
        grid.addRow(2, new Label("День:"), dayCb);
        grid.addRow(3, new Label("Время:"), timeFld);
        grid.addRow(4, new Label("Аудитория:"), roomFld);
        dlg.getDialogPane().setContent(grid);
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    int subj = Integer.parseInt(subjField.getText().trim());
                    UiHelper.runAsync(() -> {
                        try {
                            Response r = AppState.getInstance().getConnection().send(
                                new CreateScheduleRequest(grField.getText().trim(), subj,
                                    dayCb.getValue(), timeFld.getText().trim(), roomFld.getText().trim()));
                            Platform.runLater(() -> {
                                if (r.isSuccess()) { UiHelper.showInfo("Успех","Занятие добавлено"); loadSchedule(grField.getText().trim()); }
                                else UiHelper.showError("Ошибка", r.getMessage());
                            });
                        } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка", e.getMessage())); }
                    });
                } catch (NumberFormatException ex) { UiHelper.showError("Ошибка","Неверный ID предмета"); }
            }
            return null;
        });
        dlg.showAndWait();
    }
}
