package software.ulpgc.kata4;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.kata4.control.TaskService;
import software.ulpgc.kata4.io.InMemoryTaskRepository;
import software.ulpgc.kata4.model.Task;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceTest {
    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(new InMemoryTaskRepository());
    }

    @Test
    void shouldCreateAndListTasks() {
        Task first = service.createTask("  Prepare Kata 4  ", false);
        Task second = service.createTask("Write unit tests", true);

        assertEquals(1, first.id());
        assertEquals("Prepare Kata 4", first.title());
        assertFalse(first.completed());

        assertEquals(List.of(first, second), service.listTasks());
    }

    @Test
    void shouldReturnTaskById() {
        Task created = service.createTask("Review Javalin docs", false);

        Task found = service.getTask(created.id());

        assertEquals(created, found);
    }

    @Test
    void shouldUpdateExistingTask() {
        Task created = service.createTask("Initial title", false);

        Task updated = service.updateTask(created.id(), "Updated title", true);

        assertEquals(created.id(), updated.id());
        assertEquals("Updated title", updated.title());
        assertTrue(updated.completed());
        assertEquals(updated, service.getTask(created.id()));
    }

    @Test
    void shouldRejectBlankOrNullTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.createTask("   ", false));
        assertThrows(IllegalArgumentException.class, () -> service.createTask(null, false));

        Task created = service.createTask("Valid task", false);
        assertThrows(IllegalArgumentException.class, () -> service.updateTask(created.id(), "", true));
    }

    @Test
    void shouldThrowWhenTaskDoesNotExist() {
        assertThrows(NoSuchElementException.class, () -> service.getTask(999));
        assertThrows(NoSuchElementException.class, () -> service.updateTask(999, "New title", true));
    }
}
