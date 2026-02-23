package common;

/**
 * Observer pattern for real-time task state change notifications.
 */
public interface TaskObserver {
    void onTaskUpdated(Task task, String event);
}
