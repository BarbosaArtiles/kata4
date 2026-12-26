package software.ulpgc.kata4.io;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.kata4.control.TaskService;
import software.ulpgc.kata4.model.Task;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

public class TaskWebService {
    private static final String JSON_CONTENT_TYPE = "application/json";

    private final TaskService service;
    private final Gson gson;
    private final Javalin app;

    public TaskWebService(TaskService service, Gson gson) {
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.gson = Objects.requireNonNull(gson, "gson must not be null");
        this.app = configureApp();
    }

    public void start(int port) {
        app.start(port);
    }

    public void stop() {
        app.stop();
    }

    private Javalin configureApp() {
        Javalin javalin = Javalin.create();

        javalin.get("/tasks", this::handleListTasks);
        javalin.get("/tasks/{id}", this::handleGetTask);
        javalin.post("/tasks", this::handleCreateTask);
        javalin.put("/tasks/{id}", this::handleUpdateTask);

        javalin.exception(IllegalArgumentException.class, (e, ctx) ->
                respondJson(ctx, 400, Map.of("error", e.getMessage())));
        javalin.exception(JsonSyntaxException.class, (e, ctx) ->
                respondJson(ctx, 400, Map.of("error", "Invalid JSON body")));
        javalin.exception(NoSuchElementException.class, (e, ctx) ->
                respondJson(ctx, 404, Map.of("error", e.getMessage())));

        return javalin;
    }

    private void handleListTasks(Context ctx) {
        respondJson(ctx, 200, service.listTasks());
    }

    private void handleGetTask(Context ctx) {
        int id = parseId(ctx);
        Task task = service.getTask(id);
        respondJson(ctx, 200, task);
    }

    private void handleCreateTask(Context ctx) {
        Task payload = parseTaskBody(ctx);
        Task created = service.createTask(payload.title(), payload.completed());
        respondJson(ctx, 201, created);
    }

    private void handleUpdateTask(Context ctx) {
        int id = parseId(ctx);
        Task payload = parseTaskBody(ctx);
        Task updated = service.updateTask(id, payload.title(), payload.completed());
        respondJson(ctx, 200, updated);
    }

    private int parseId(Context ctx) {
        String rawId = ctx.pathParam("id");
        try {
            return Integer.parseInt(rawId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Task id must be an integer: " + rawId);
        }
    }

    private Task parseTaskBody(Context ctx) {
        String body = ctx.body();
        if (body.isBlank()) {
            throw new IllegalArgumentException("Request body must not be empty");
        }
        Task payload = gson.fromJson(body, Task.class);
        if (payload == null) {
            throw new IllegalArgumentException("Request body must be a valid JSON object");
        }
        return payload;
    }

    private void respondJson(Context ctx, int status, Object body) {
        ctx.status(status)
                .contentType(JSON_CONTENT_TYPE)
                .result(gson.toJson(body));
    }
}
