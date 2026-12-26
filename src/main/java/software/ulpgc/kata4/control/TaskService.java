package software.ulpgc.kata4.control;

import software.ulpgc.kata4.model.Task;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public class TaskService {
    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    public List<Task> listTasks() {
        return repository.findAll();
    }

    public Task getTask(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + id));
    }

    public Task createTask(String title, boolean completed) {
        String normalizedTitle = validateTitle(title);
        return repository.save(normalizedTitle, completed);
    }

    public Task updateTask(int id, String title, boolean completed) {
        String normalizedTitle = validateTitle(title);
        return repository.update(id, normalizedTitle, completed)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + id));
    }

    private String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title must not be blank");
        }
        return title.trim();
    }
}
