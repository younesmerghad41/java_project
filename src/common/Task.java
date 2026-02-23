package common;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Task implements Serializable, Comparable<Task> {
    private static final long serialVersionUID = 1L;

    public enum Priority { LOW, MEDIUM, HIGH }
    public enum Status { TODO, IN_PROGRESS, DONE }

    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private final LocalDateTime createdAt;
    private LocalDateTime deadline;
    private String ownerUsername;

    // Distributed execution fields (V2)
    private String masterJar;       // e.g. SplitProcessMerge.jar
    private String masterOptions;   // e.g. "2"
    private String slaveJar;        // e.g. Filters.jar
    private String slaveOptions;    // e.g. "gray"
    private String[] inputFiles;    // e.g. ["myimage.png"]

    public Task(String id, String title, String description, Priority priority, LocalDateTime deadline, String ownerUsername) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = Status.TODO;
        this.createdAt = LocalDateTime.now();
        this.deadline = deadline;
        this.ownerUsername = ownerUsername;
    }

    @Override
    public int compareTo(Task other) {
        // Higher priority first, then earlier deadline
        int cmp = other.priority.ordinal() - this.priority.ordinal();
        if (cmp != 0) return cmp;
        if (this.deadline != null && other.deadline != null)
            return this.deadline.compareTo(other.deadline);
        return 0;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public String getOwnerUsername() { return ownerUsername; }
    public void setOwnerUsername(String ownerUsername) { this.ownerUsername = ownerUsername; }
    public String getMasterJar() { return masterJar; }
    public void setMasterJar(String masterJar) { this.masterJar = masterJar; }
    public String getMasterOptions() { return masterOptions; }
    public void setMasterOptions(String masterOptions) { this.masterOptions = masterOptions; }
    public String getSlaveJar() { return slaveJar; }
    public void setSlaveJar(String slaveJar) { this.slaveJar = slaveJar; }
    public String getSlaveOptions() { return slaveOptions; }
    public void setSlaveOptions(String slaveOptions) { this.slaveOptions = slaveOptions; }
    public String[] getInputFiles() { return inputFiles; }
    public void setInputFiles(String[] inputFiles) { this.inputFiles = inputFiles; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Priority: %s | Status: %s | Owner: %s",
                id, title, priority, status, ownerUsername);
    }
}
