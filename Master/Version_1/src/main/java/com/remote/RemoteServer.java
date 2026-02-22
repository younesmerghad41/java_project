package com.remote;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RemoteServer {
    private static final int PORT = 5000;
    private static final int WORKER_THREADS = 4;
    private static final TaskScheduler scheduler = new TaskScheduler(WORKER_THREADS);

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT + " with " + WORKER_THREADS + " workers.");
            while (true) {
                Socket clientSocket = serverSocket.accept();
                // Client handling is fast: it only receives files and submits to queue
                new Thread(() -> handleInitialClientContact(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleInitialClientContact(Socket socket) {
        Path tempDir = null;
        try (DataInputStream in = new DataInputStream(socket.getInputStream());
                DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            // 1. Receive Priority
            int priority = in.readInt();
            System.out.println("New connection: Priority " + priority);

            // Status: En attente
            sendStatus(out, "En attente");

            // Create a unique temporary directory for this session
            tempDir = Files.createTempDirectory("remote-exec-" + UUID.randomUUID());

            // 2. Receive Files
            int fileCount = in.readInt();
            String jarFileName = null;
            for (int i = 0; i < fileCount; i++) {
                String fileName = in.readUTF();
                long fileSize = in.readLong();
                Path filePath = tempDir.resolve(fileName);

                try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                    byte[] buffer = new byte[8192];
                    long remaining = fileSize;
                    while (remaining > 0) {
                        int read = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                        if (read == -1)
                            break;
                        fos.write(buffer, 0, read);
                        remaining -= read;
                    }
                }
                if (fileName.endsWith(".jar")) {
                    jarFileName = fileName;
                }
            }

            // 3. Receive Arguments
            int argCount = in.readInt();
            List<String> arguments = new ArrayList<>();
            for (int i = 0; i < argCount; i++) {
                arguments.add(in.readUTF());
            }

            if (jarFileName == null) {
                String error = "Error: No JAR file provided.";
                sendOutput(out, error);
                sendStatus(out, "Terminé (Error)");
                socket.close();
                return;
            }

            // Create and submit task
            Task task = new Task(priority, jarFileName, arguments, tempDir, socket, out);
            scheduler.submit(task);
            System.out.println("Task submitted to scheduler with priority " + priority);

            // NOTE: We DO NOT close the socket or streams here.
            // The TaskScheduler will handle communication and closing.

        } catch (Exception e) {
            e.printStackTrace();
            if (tempDir != null) {
                deleteDirectory(tempDir.toFile());
            }
            try {
                socket.close();
            } catch (IOException io) {
                io.printStackTrace();
            }
        }
    }

    private static void sendStatus(DataOutputStream out, String status) throws IOException {
        out.writeUTF("STATUS: " + status);
        out.flush();
    }

    private static void sendOutput(DataOutputStream out, String output) throws IOException {
        byte[] bytes = output.getBytes("UTF-8");
        out.writeLong(bytes.length);
        out.write(bytes);
        out.flush();
    }

    private static void deleteDirectory(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteDirectory(file);
            }
        }
        dir.delete();
    }
}
