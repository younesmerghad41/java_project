package com.remote;

import java.io.DataOutputStream;
import java.net.Socket;
import java.nio.file.Path;
import java.util.List;

public class Task implements Comparable<Task> {
    private final int priority;
    private final String jarFileName;
    private final List<String> arguments;
    private final Path tempDir;
    private final Socket clientSocket;
    private final DataOutputStream out;

    public Task(int priority, String jarFileName, List<String> arguments, Path tempDir, Socket clientSocket,
            DataOutputStream out) {
        this.priority = priority;
        this.jarFileName = jarFileName;
        this.arguments = arguments;
        this.tempDir = tempDir;
        this.clientSocket = clientSocket;
        this.out = out;
    }

    public int getPriority() {
        return priority;
    }

    public String getJarFileName() {
        return jarFileName;
    }

    public List<String> getArguments() {
        return arguments;
    }

    public Path getTempDir() {
        return tempDir;
    }

    public Socket getClientSocket() {
        return clientSocket;
    }

    public DataOutputStream getOutputStream() {
        return out;
    }

    @Override
    public int compareTo(Task other) {
        // Lower integer means higher priority
        return Integer.compare(this.priority, other.priority);
    }
}
