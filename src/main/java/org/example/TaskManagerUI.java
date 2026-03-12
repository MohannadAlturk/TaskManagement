package org.example;

import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import org.example.model.Task;
import org.example.repository.TaskRepository;
import org.example.service.TaskService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class TaskManagerUI extends Application {

    private TaskService service;
    private TableView<Task> table;
    private ObservableList<Task> taskList;

    private TextField searchField;

    @Override
    public void start(Stage stage) throws Exception {

        service = new TaskService(new TaskRepository());

        stage.setTitle("Task Manager");

        table = new TableView<>();
        taskList = FXCollections.observableArrayList();

        TableColumn<Task,Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());

        TableColumn<Task,String> titleCol = new TableColumn<>("Titel");
        titleCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getTitle()));

        TableColumn<Task,Integer> priorityCol = new TableColumn<>("Priorität");
        priorityCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getPriority()).asObject());

        TableColumn<Task,LocalDate> dateCol = new TableColumn<>("Fällig");
        dateCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDueDate()));

        table.getColumns().addAll(idCol,titleCol,priorityCol,dateCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setItems(taskList);

        refreshTasks();

        /* -------- Form -------- */

        TextField titleField = new TextField();
        titleField.setPromptText("Titel");

        TextField descField = new TextField();
        descField.setPromptText("Beschreibung");

        Spinner<Integer> prioritySpinner = new Spinner<>(1,5,1);

        DatePicker dueDate = new DatePicker();

        Button addBtn = new Button("➕ Task");
        Button deleteBtn = new Button("🗑 Löschen");

        addBtn.getStyleClass().add("btn-primary");
        deleteBtn.getStyleClass().add("btn-danger");

        addBtn.setOnAction(e -> {

            try {

                Task task = new Task(
                        titleField.getText(),
                        descField.getText(),
                        prioritySpinner.getValue(),
                        dueDate.getValue()
                );

                service.createTask(task);

                titleField.clear();
                descField.clear();
                dueDate.setValue(null);

                refreshTasks();

            } catch (Exception ex) {
                showError(ex.getMessage());
            }

        });

        deleteBtn.setOnAction(e -> {

            Task selected = table.getSelectionModel().getSelectedItem();

            if(selected == null){
                showError("Bitte Task auswählen");
                return;
            }

            try {
                service.deleteTask(selected.getId());
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            try {
                refreshTasks();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }

        });

        HBox form = new HBox(10,
                titleField,
                descField,
                prioritySpinner,
                dueDate,
                addBtn,
                deleteBtn
        );

        form.setPadding(new Insets(10));

        /* -------- Search -------- */

        searchField = new TextField();
        searchField.setPromptText("🔍 Task suchen...");

        searchField.textProperty().addListener((obs,oldV,newV)-> {
            try {
                filterTasks();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });

        /* -------- Layout -------- */

        VBox root = new VBox(10,
                searchField,
                table,
                form
        );

        root.setPadding(new Insets(15));

        Scene scene = new Scene(root,900,550);

        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.show();
    }

    private void refreshTasks() throws SQLException {

        List<Task> tasks = service.getAllTasks();
        taskList.setAll(tasks);

    }

    private void filterTasks() throws SQLException {

        String search = searchField.getText().toLowerCase();

        List<Task> filtered = service.getAllTasks()
                .stream()
                .filter(t -> t.getTitle().toLowerCase().contains(search))
                .collect(Collectors.toList());

        taskList.setAll(filtered);
    }

    private void showError(String msg){

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Fehler");
        alert.setContentText(msg);
        alert.showAndWait();

    }
}