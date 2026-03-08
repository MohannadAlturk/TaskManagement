package org.example;

import org.example.model.Task;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import org.example.repository.TaskRepository;
import org.example.service.TaskService;

public class Main {

    public static void main(String[] args) throws SQLException {
        Scanner scanner = new Scanner(System.in);
        TaskRepository repository = new TaskRepository();
        TaskService service = new TaskService(repository);

        while (true) {
            System.out.println("\n--- Task Manager ---");
            System.out.println("1 -> Task erstellen");
            System.out.println("2 -> Alle Tasks anzeigen");
            System.out.println("3 -> Task löschen");
            System.out.println("0 -> Beenden");
            System.out.print("Eingabe: ");
            String input = scanner.nextLine();

            switch (input) {
                case "1":
                    System.out.print("Titel: ");
                    String title = scanner.nextLine();
                    System.out.print("Beschreibung: ");
                    String description = scanner.nextLine();
                    System.out.print("Priorität (1-5): ");
                    int priority = Integer.parseInt(scanner.nextLine());
                    System.out.print("Fälligkeitsdatum (YYYY-MM-DD): ");
                    LocalDate dueDate = LocalDate.parse(scanner.nextLine());

                    Task task = new Task(title, description, priority, dueDate);

                    try {
                        service.createTask(task);
                        System.out.println("Task erfolgreich erstellt!");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Fehler: " + e.getMessage());
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;

                case "2":
                    List<Task> tasks = service.getAllTasks();
                    if (tasks.isEmpty()) {
                        System.out.println("Keine Tasks vorhanden.");
                    } else {
                        System.out.println("\n--- Alle Tasks ---");
                        for (Task t : tasks) {
                            System.out.printf("ID: %d | Titel: %s | Priorität: %d | Fällig: %s\n",
                                    t.getId(), t.getTitle(), t.getPriority(), t.getDueDate());
                        }
                    }
                    break;

                case "3":
                    System.out.print("ID des zu löschenden Tasks: ");
                    int id = Integer.parseInt(scanner.nextLine());
                    service.deleteTask(id);
                    System.out.println("Task gelöscht (wenn ID vorhanden).");
                    break;

                case "0":
                    System.out.println("Programm beendet.");
                    return;

                default:
                    System.out.println("Ungültige Eingabe!");
            }
        }
    }
}
