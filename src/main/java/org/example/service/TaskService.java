package org.example.service;

import org.example.model.Task;
import org.example.repository.TaskRepository;
import org.example.validation.TaskValidator;

import java.sql.SQLException;
import java.util.List;

public class TaskService {
    private TaskRepository repository;

    public TaskService(TaskRepository repository){
        this.repository = new TaskRepository();
    }

    public void createTask(Task task) throws SQLException {
        TaskValidator.validate(task);
        this.repository.save(task);
    }

    public List<Task> getAllTasks() throws SQLException {
        TaskRepository repo = new TaskRepository();
        return repo.findAll();
    }

    public void deleteTask(int id) throws SQLException {
        TaskRepository repo = new TaskRepository();
        repo.deleteById(id);
    }
}
