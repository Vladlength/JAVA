package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.dto.PerformanceReport;
import by.bsuir.edu.common.request.GetPerformanceReportRequest;
import by.bsuir.edu.common.response.*;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;

public class ReportsTab {
    private final TableView<PerformanceReport> table = new TableView<>();
    private final ObservableList<PerformanceReport> data = FXCollections.observableArrayList();
    private final Label statusLabel = new Label();

    public VBox build() {
        TextField groupField = new TextField(); groupField.setPromptText("Группа (пусто = все)"); groupField.setPrefWidth(180);
        Button btnGenerate = UiHelper.primaryBtn("Сформировать отчёт");
        btnGenerate.setOnAction(e -> loadReport(groupField.getText().trim().isEmpty() ? null : groupField.getText().trim()));
        statusLabel.setStyle("-fx-text-fill:#64748b;-fx-font-size:12px;");

        HBox header = UiHelper.toolbar(UiHelper.pageTitle("Отчёт об успеваемости"),
            UiHelper.hSpacer(), new Label("Группа:"), groupField, btnGenerate);

        setupTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox toolbar = UiHelper.toolbar(UiHelper.hSpacer(), statusLabel);
        VBox card = UiHelper.card(header, toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox root = new VBox(card);
        VBox.setVgrow(root, Priority.ALWAYS);
        return root;
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        table.setItems(data);
        table.setPlaceholder(new Label("Нажмите «Сформировать отчёт»"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<PerformanceReport,String> cName  = new TableColumn<>("ФИО");
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        TableColumn<PerformanceReport,String> cGroup = new TableColumn<>("Группа");
        cGroup.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGroup()));
        cGroup.setMaxWidth(110);
        TableColumn<PerformanceReport,String> cAvg   = new TableColumn<>("Средний балл");
        cAvg.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getAverageGrade())));
        cAvg.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty||s==null){setText(null);setStyle("");return;}
                setText(s);
                double v = Double.parseDouble(s.replace(',','.'));
                setStyle(v>=7?"-fx-text-fill:#16a34a;-fx-font-weight:bold;":v>=5?"-fx-text-fill:#d97706;":"-fx-text-fill:#dc2626;");
            }
        });
        cAvg.setMaxWidth(120);
        TableColumn<PerformanceReport,String> cTotal  = new TableColumn<>("Кол-во оценок");
        cTotal.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotalGrades())));
        cTotal.setMaxWidth(120);
        TableColumn<PerformanceReport,String> cAtt    = new TableColumn<>("Посещаемость");
        cAtt.setCellValueFactory(c -> new SimpleStringProperty(
            String.format("%.0f%% (%d/%d)", c.getValue().getAttendancePercent(),
                c.getValue().getAttendedLessons(), c.getValue().getTotalLessons())));
        cAtt.setMaxWidth(150);

        table.getColumns().addAll(cName, cGroup, cAvg, cTotal, cAtt);
    }

    private void loadReport(String group) {
        statusLabel.setText("Формирование отчёта...");
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetPerformanceReportRequest(group));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(rp -> { if (rp instanceof PerformanceReport pr) data.add(pr); });
                        double avgAll = data.stream().mapToDouble(PerformanceReport::getAverageGrade).average().orElse(0);
                        statusLabel.setText("Учащихся: "+data.size()+"  |  Средний балл по группе: "+String.format("%.2f", avgAll));
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }
}
