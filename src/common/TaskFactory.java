package common;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Factory Pattern — creates different types of Task instances.
 */
public class TaskFactory {

    public enum TaskType { SIMPLE, DISTRIBUTED }

    public static Task createTask(TaskType type, String title, String description,
                                  Task.Priority priority, LocalDateTime deadline, String owner) {
        String id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Task task = new Task(id, title, description, priority, deadline, owner);

        switch (type) {
            case SIMPLE:
                // V1: Master runs the JAR locally
                break;
            case DISTRIBUTED:
                // V2: requires masterJar + slaveJar to be set afterwards
                task.setStatus(Task.Status.TODO);
                break;
        }
        return task;
    }
}
