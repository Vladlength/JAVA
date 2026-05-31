package by.bsuir.edu.client.ui;
import by.bsuir.edu.client.state.AppState;
import by.bsuir.edu.client.ui.tabs.*;
import by.bsuir.edu.common.dto.AuthData;
import by.bsuir.edu.common.model.Role;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class MainScene {
    private final Stage stage;
    private StackPane contentArea;
    private Button activeButton;

    public MainScene(Stage stage) { this.stage = stage; }

    public Scene build() {
        BorderPane root = new BorderPane();
        root.setLeft(buildSidebar());
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color:#f1f5f9;-fx-padding:20;");
        root.setCenter(contentArea);
        root.setBottom(buildStatusBar());
        showStudents();
        return new Scene(root, 1100, 720);
    }

    private VBox buildSidebar() {
        VBox sb = new VBox();
        sb.setPrefWidth(210);
        sb.setStyle("-fx-background-color:#1e293b;");

        Label appTitle = new Label("🎓 Edu Portal");
        appTitle.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#f8fafc;-fx-padding:18 16 4 16;");
        Label appSub = new Label("БГУИР · Успеваемость");
        appSub.setStyle("-fx-font-size:10px;-fx-text-fill:#64748b;-fx-padding:0 16 14 16;");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-background-color:#334155;");

        AuthData auth = AppState.getInstance().getAuthData();
        boolean isAdmin   = auth.getRole() == Role.ADMIN;
        boolean isTeacher = auth.getRole() == Role.TEACHER;
        boolean isStudent = auth.getRole() == Role.STUDENT;

        VBox nav = new VBox(2);
        nav.setPadding(new Insets(10, 8, 10, 8));

        if (isAdmin || isTeacher) {
            nav.getChildren().add(sectionLabel("УЧАЩИЕСЯ"));
            nav.getChildren().add(navBtn("👥  Учащиеся",       this::showStudents));
        }

        nav.getChildren().add(sectionLabel("УСПЕВАЕМОСТЬ"));
        nav.getChildren().add(navBtn("📋  Журнал оценок",  this::showGrades));
        nav.getChildren().add(navBtn("📅  Посещаемость",   this::showAttendance));

        if (isAdmin || isTeacher) {
            nav.getChildren().add(navBtn("📊  Отчёты",          this::showReports));
        }

        nav.getChildren().add(sectionLabel("РАСПИСАНИЕ"));
        nav.getChildren().add(navBtn("🗓  Расписание",      this::showSchedule));

        nav.getChildren().add(sectionLabel("СООБЩЕНИЯ"));
        nav.getChildren().add(navBtn("🔔  Уведомления",     this::showNotifications));

        if (isAdmin) {
            nav.getChildren().add(sectionLabel("АДМИНИСТРИРОВАНИЕ"));
            nav.getChildren().add(navBtn("👤  Пользователи",    this::showUsers));
        }

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);

        Separator sep2 = new Separator(); sep2.setStyle("-fx-background-color:#334155;");

        Label userInfo = new Label("👤 " + auth.getLogin() + "  [" + auth.getRole().name() + "]");
        userInfo.setStyle("-fx-text-fill:#94a3b8;-fx-font-size:11px;-fx-padding:10 16;");
        Button btnLogout = new Button("Выход");
        btnLogout.setStyle("-fx-background-color:#ef4444;-fx-text-fill:white;-fx-background-radius:4;-fx-cursor:hand;-fx-padding:4 12;");
        btnLogout.setOnAction(e -> doLogout());
        HBox userBox = new HBox(8, userInfo, btnLogout);
        userBox.setPadding(new Insets(8)); userBox.setAlignment(Pos.CENTER_LEFT);

        sb.getChildren().addAll(appTitle, appSub, sep1, nav, spacer, sep2, userBox);
        return sb;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill:#475569;-fx-font-size:10px;-fx-font-weight:bold;-fx-padding:10 8 4 8;");
        return l;
    }

    private Button navBtn(String text, Runnable action) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color:transparent;-fx-text-fill:#cbd5e1;-fx-font-size:13px;-fx-padding:8 12;-fx-background-radius:6;-fx-cursor:hand;");
        b.setOnMouseEntered(e -> { if (b != activeButton) b.setStyle("-fx-background-color:#334155;-fx-text-fill:#f1f5f9;-fx-font-size:13px;-fx-padding:8 12;-fx-background-radius:6;-fx-cursor:hand;"); });
        b.setOnMouseExited(e  -> { if (b != activeButton) b.setStyle("-fx-background-color:transparent;-fx-text-fill:#cbd5e1;-fx-font-size:13px;-fx-padding:8 12;-fx-background-radius:6;-fx-cursor:hand;"); });
        b.setOnAction(e -> { setActive(b); action.run(); });
        return b;
    }

    private void setActive(Button b) {
        if (activeButton != null)
            activeButton.setStyle("-fx-background-color:transparent;-fx-text-fill:#cbd5e1;-fx-font-size:13px;-fx-padding:8 12;-fx-background-radius:6;-fx-cursor:hand;");
        activeButton = b;
        b.setStyle("-fx-background-color:#2e75b6;-fx-text-fill:white;-fx-font-size:13px;-fx-font-weight:bold;-fx-padding:8 12;-fx-background-radius:6;-fx-cursor:hand;");
    }

    private void show(javafx.scene.Node node) {
        contentArea.getChildren().setAll(node);
    }

    private void showStudents()      { show(new StudentsTab().build()); }
    private void showGrades()        { show(new GradesTab().build()); }
    private void showAttendance()    { show(new AttendanceTab().build()); }
    private void showReports()       { show(new ReportsTab().build()); }
    private void showSchedule()      { show(new ScheduleTab().build()); }
    private void showNotifications() { show(new NotificationsTab().build()); }
    private void showUsers()         { show(new UsersTab().build()); }

    private HBox buildStatusBar() {
        Label l = new Label("Образовательная система БГУИР  |  Сервер: localhost:7777  |  Пользователь: " +
            AppState.getInstance().getAuthData().getLogin());
        l.setStyle("-fx-text-fill:#64748b;-fx-font-size:11px;");
        HBox sb = new HBox(l); sb.setPadding(new Insets(4,12,4,12));
        sb.setStyle("-fx-background-color:#e2e8f0;-fx-border-color:#cbd5e1;-fx-border-width:1 0 0 0;");
        return sb;
    }

    private void doLogout() {
        AppState.getInstance().logout();
        stage.setTitle("Образовательный портал — Вход");
        stage.setScene(new LoginScene(stage).build());
        stage.setWidth(500); stage.setHeight(480); stage.centerOnScreen();
    }
}
