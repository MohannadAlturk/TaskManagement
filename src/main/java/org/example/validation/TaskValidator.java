package org.example.validation;
import org.example.model.Task;

import java.time.LocalDate;

public class TaskValidator {

    public static void validate(Task task){
        if(task.getTitle() == null || task.getTitle().length() < 3){
            throw new IllegalArgumentException("Title must have at least 3 characters");
        }

        if(task.getTitle().length() > 100){
            throw new IllegalArgumentException("Title too long");
        }

        if(task.getPriority() < 1 || task.getPriority() > 5){
            throw new IllegalArgumentException("Priority must be between 1 and 5");
        }

        if(task.getDueDate().isBefore(LocalDate.now())){
            throw new IllegalArgumentException("Due date cannot be in the past");
        }
    }
}
