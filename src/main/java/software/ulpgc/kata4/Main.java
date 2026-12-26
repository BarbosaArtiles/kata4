package software.ulpgc.kata4;

import com.google.gson.Gson;
import software.ulpgc.kata4.control.TaskRepository;
import software.ulpgc.kata4.control.TaskService;
import software.ulpgc.kata4.io.InMemoryTaskRepository;
import software.ulpgc.kata4.io.TaskWebService;

public class Main {
    private static final int PORT = 7070;

    public static void main(String[] args) {
        TaskRepository repository = new InMemoryTaskRepository();
        TaskService service = new TaskService(repository);
        seedInitialTasks(service);

        TaskWebService webService = new TaskWebService(service, new Gson());
        webService.start(PORT);
    }

    private static void seedInitialTasks(TaskService service) {
        service.createTask("Review Javalin documentation", true);
        service.createTask("Verify HTTP endpoints with curl", false);
    }
}
