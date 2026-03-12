package org.example;

import org.example.model.Task;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import org.example.repository.TaskRepository;
import org.example.service.TaskService;

public class Main {

    public static void main(String[] args) {
        TaskManagerUI.launch(TaskManagerUI.class, args);
    }
}
