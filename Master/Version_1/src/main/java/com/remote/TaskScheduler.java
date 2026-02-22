package com.remote;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.PriorityBlockingQueue;

public class TaskScheduler {
    private final PriorityBlockingQueue<Task> taskQueue = new PriorityBlockingQueue<>();
    private final int workerCount;
    private final List<Thread> workers = new ArrayList<>();

    public TaskScheduler(int workerCount) {
        this.workerCount = workerCount;
        for (int i = 0; i < workerCount; i++) {
            Thread worker = new Thread(this::workerLoop, "Worker-" + i);
            worker.start();
            workers.add(worker);
        }
    }

    private void workerLoop() {
        while (true) {
            try {
                Task task = taskQueue.take();
                processTask(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void processTask(Task task) {
        DataOutputStream out = task.getOutputStream();
        Path tempDir = task.getTempDir();
        try {
            // Status: In progress
            sendStatus(out, "In progress");

            // Execute JAR
            List<String> command = new ArrayList<>();
            command.add("java");
            command.add("-jar");
            command.add(tempDir.resolve(task.getJarFileName()).toString());
            command.addAll(task.getArguments());

            System.out.println(Thread.currentThread().getName() + " executing: " + String.join(" ", command));

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(tempDir.toFile());
            pb.redirectErrorStream(true);
            Process process = pb.start();

            StringBuilder outputBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    outputBuilder.append(line).append("\n");
                }
            }
            process.waitFor();

            // Send Output
            sendOutput(out, outputBuilder.toString());

            // Status: Terminé
            sendStatus(out, "Terminé");

        } catch (Exception e) {
            try {
                sendOutput(out, "Error: " + e.getMessage());
                sendStatus(out, "Terminé (Error)");
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        } finally {
            cleanup(task);
        }
    }

    private void sendStatus(DataOutputStream out, String status) throws IOException {
        out.writeUTF("STATUS: " + status);
        out.flush();
    }

    private void sendOutput(DataOutputStream out, String output) throws IOException {
        byte[] bytes = output.getBytes("UTF-8");
        out.writeLong(bytes.length);
        out.write(bytes);
        out.flush();
    }

    private void cleanup(Task task) {
        try {
            deleteDirectory(task.getTempDir().toFile());
            task.getClientSocket().close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void deleteDirectory(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteDirectory(file);
            }
        }
        dir.delete();
    }

    public void submit(Task task) {
        taskQueue.put(task);
    }
}
