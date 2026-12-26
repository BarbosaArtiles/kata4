package software.ulpgc.kata4.io;

import software.ulpgc.kata4.control.TaskRepository;
import software.ulpgc.kata4.model.Task;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Integer, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    @Override
    public List<Task> findAll() {
        return tasks.values().stream()
                .sorted(Comparator.comparingInt(Task::id))
                .toList();
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public Task save(String title, boolean completed) {
        int id = nextId.getAndIncrement();
        Task task = new Task(id, title, completed);
        tasks.put(id, task);
        return task;
    }

    @Override
    public Optional<Task> update(int id, String title, boolean completed) {
        Task updated = tasks.computeIfPresent(id, (key, existing) -> new Task(key, title, completed));
        return Optional.ofNullable(updated);
    }
}
