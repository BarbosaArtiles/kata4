package software.ulpgc.kata4.control;

import software.ulpgc.kata4.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    List<Task> findAll();

    Optional<Task> findById(int id);

    Task save(String title, boolean completed);

    Optional<Task> update(int id, String title, boolean completed);
}
