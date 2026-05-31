package by.bsuir.edu.client.ui.tabs;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.UiHelper;
import by.bsuir.edu.common.model.Student;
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

public class StudentsTab {
    private final TableView<Student> table = new TableView<>();
    private final ObservableList<Student> data = FXCollections.observableArrayList();
    private final Label statusLabel = new Label();

    public VBox build() {
        HBox header = UiHelper.toolbar(UiHelper.pageTitle("Учащиеся"), UiHelper.hSpacer(), buildSearch());
        setupTable();
        Button btnAdd = UiHelper.primaryBtn("+ Добавить");
        Button btnEdit = UiHelper.secondaryBtn("Изменить");
        Button btnRefresh = UiHelper.secondaryBtn("Обновить");
        btnAdd.setOnAction(e -> openAddDialog());
        btnEdit.setOnAction(e -> openEditDialog());
        btnRefresh.setOnAction(e -> loadAll());
        statusLabel.setStyle("-fx-text-fill:#64748b;-fx-font-size:12px;");
        HBox toolbar = UiHelper.toolbar(btnAdd, btnEdit, btnRefresh, UiHelper.hSpacer(), statusLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = UiHelper.card(header, toolbar, table);
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox root = new VBox(card);
        VBox.setVgrow(root, Priority.ALWAYS);
        loadAll();
        return root;
    }

    private HBox buildSearch() {
        TextField sf = new TextField(); sf.setPromptText("Поиск по группе..."); sf.setPrefWidth(180);
        Button btnSearch = UiHelper.primaryBtn("Найти");
        btnSearch.setOnAction(e -> {
            String g = sf.getText().trim();
            if (g.isEmpty()) loadAll(); else loadByGroup(g);
        });
        sf.setOnAction(e -> btnSearch.fire());
        return UiHelper.toolbar(sf, btnSearch);
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        table.setItems(data);
        table.setPlaceholder(new Label("Нет данных"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Student,String> cId   = new TableColumn<>("ID");
        cId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        cId.setMaxWidth(60);

        TableColumn<Student,String> cName = new TableColumn<>("ФИО");
        cName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));

        TableColumn<Student,String> cGroup = new TableColumn<>("Группа");
        cGroup.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGroup()));
        cGroup.setMaxWidth(120);

        TableColumn<Student,String> cActive = new TableColumn<>("Статус");
        cActive.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActive() ? "Активен" : "Отчислен"));
        cActive.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty||s==null){setText(null);setStyle("");return;}
                setText(s);
                setStyle("Активен".equals(s)?"-fx-text-fill:#16a34a;-fx-font-weight:bold;":"-fx-text-fill:#dc2626;");
            }
        });
        cActive.setMaxWidth(90);

        table.getColumns().addAll(cId, cName, cGroup, cActive);
    }

    private void loadAll() {
        setStatus("Загрузка...");
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetStudentsRequest(null));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(s -> { if (s instanceof Student st) data.add(st); });
                        setStatus("Записей: " + data.size());
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }

    private void loadByGroup(String group) {
        UiHelper.runAsync(() -> {
            try {
                Response r = AppState.getInstance().getConnection().send(new GetStudentsRequest(group));
                Platform.runLater(() -> {
                    if (r instanceof DataResponse<?> dr && dr.getData() instanceof List<?> list) {
                        data.clear();
                        list.forEach(s -> { if (s instanceof Student st) data.add(st); });
                        setStatus("Найдено: " + data.size());
                    } else UiHelper.showError("Ошибка", r.getMessage());
                });
            } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка сети", e.getMessage())); }
        });
    }

    private void openAddDialog() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Добавить учащегося"); dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField fnField = new TextField(); fnField.setPromptText("Имя");
        TextField lnField = new TextField(); lnField.setPromptText("Фамилия");
        TextField patField = new TextField(); patField.setPromptText("Отчество");
        TextField grField = new TextField(); grField.setPromptText("Группа (напр. 414371)");

        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Имя:"), fnField);
        grid.addRow(1, new Label("Фамилия:"), lnField);
        grid.addRow(2, new Label("Отчество:"), patField);
        grid.addRow(3, new Label("Группа:"), grField);
        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                UiHelper.runAsync(() -> {
                    try {
                        Response r = AppState.getInstance().getConnection().send(
                            new CreateStudentRequest(fnField.getText().trim(), lnField.getText().trim(),
                                patField.getText().trim(), grField.getText().trim()));
                        Platform.runLater(() -> {
                            if (r.isSuccess()) { UiHelper.showInfo("Успех", "Учащийся добавлен"); loadAll(); }
                            else UiHelper.showError("Ошибка", r.getMessage());
                        });
                    } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка", e.getMessage())); }
                });
            }
            return null;
        });
        dlg.showAndWait();
    }

    private void openEditDialog() {
        Student sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { UiHelper.showInfo("Выберите запись", "Выберите учащегося в таблице"); return; }

        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Изменить учащегося"); dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField fnField = new TextField(sel.getFirstName());
        TextField lnField = new TextField(sel.getLastName());
        TextField patField = new TextField(sel.getPatronymic() != null ? sel.getPatronymic() : "");
        TextField grField = new TextField(sel.getGroup());
        CheckBox activeBox = new CheckBox("Активен"); activeBox.setSelected(sel.isActive());

        GridPane grid = new GridPane(); grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Имя:"), fnField);
        grid.addRow(1, new Label("Фамилия:"), lnField);
        grid.addRow(2, new Label("Отчество:"), patField);
        grid.addRow(3, new Label("Группа:"), grField);
        grid.addRow(4, new Label("Статус:"), activeBox);
        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                UiHelper.runAsync(() -> {
                    try {
                        Response r = AppState.getInstance().getConnection().send(
                            new UpdateStudentRequest(sel.getId(), fnField.getText().trim(),
                                lnField.getText().trim(), patField.getText().trim(),
                                grField.getText().trim(), activeBox.isSelected()));
                        Platform.runLater(() -> {
                            if (r.isSuccess()) { UiHelper.showInfo("Успех","Данные обновлены"); loadAll(); }
                            else UiHelper.showError("Ошибка", r.getMessage());
                        });
                    } catch (Exception e) { Platform.runLater(() -> UiHelper.showError("Ошибка", e.getMessage())); }
                });
            }
            return null;
        });
        dlg.showAndWait();
    }

    private void setStatus(String s) { Platform.runLater(() -> statusLabel.setText(s)); }
}
