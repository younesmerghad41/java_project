package client;

import common.*;

import java.io.*;
import java.net.Socket;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Client (User) application — interactive CLI.
 *
 * Usage: java -jar User.jar <MasterIPAddress> <PortUser>
 */
public class ClientApp {

    private Socket             socket;
    private ObjectOutputStream out;
    private ObjectInputStream  in;
    private final Scanner      scanner = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Usage: java -jar User.jar <MasterIPAddress> <PortUser>");
            System.exit(1);
        }
        new ClientApp().run(args[0], Integer.parseInt(args[1]));
    }

    public void run(String host, int port) throws Exception {
        socket = new Socket(host, port);
        out    = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in     = new ObjectInputStream(socket.getInputStream());

        System.out.println("=== Connected to Master at " + host + ":" + port + " ===");

        // Start notification listener thread
        new Thread(this::listenNotifications, "NotifListener").start();

        // Login loop
        if (!login()) { System.out.println("Authentication failed. Exiting."); return; }

        // Main menu
        mainMenu();
        socket.close();
    }

    // ── Login ────────────────────────────────────────────────────────────────

    private boolean login() throws Exception {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        send(new Message(Message.Type.LOGIN, username + ":" + password));
        Message resp = (Message) in.readObject();

        if (resp.getType() == Message.Type.LOGIN_OK) {
            String[] parts = resp.getPayload().split("\\|");
            System.out.println("\n✓ Welcome " + parts[0] + " [" + parts[1] + "]");
            System.out.println("  Email: " + parts[2] + "  Phone: " + parts[3]);
            return true;
        } else {
            System.out.println("✗ " + resp.getPayload());
            return false;
        }
    }

    // ── Main menu ────────────────────────────────────────────────────────────

    private void mainMenu() throws Exception {
        while (true) {
            System.out.println("""

            ┌─── MENU ────────────────────────────────┐
            │  1. List my tasks                        │
            │  2. Create task                          │
            │  3. Update task status                   │
            │  4. Delete task (admin)                  │
            │  5. Execute V2  (distributed)            │
            │  0. Quit                                 │
            └─────────────────────────────────────────┘
            """);
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> listTasks();
                case "2" -> createTask();
                case "3" -> updateTask();
                case "4" -> deleteTask();
                case "5" -> execV2();
                case "0" -> { System.out.println("Goodbye!"); return; }
                default  -> System.out.println("Invalid choice.");
            }
        }
    }

    // ── Task operations ──────────────────────────────────────────────────────

    private void listTasks() throws Exception {
        send(new Message(Message.Type.GET_TASKS));
        Message resp = (Message) in.readObject();
        System.out.println("\n── Your Tasks ──────────────────────────────");
        System.out.println(resp.getPayload().isBlank() ? "(none)" : resp.getPayload());
    }

    private void createTask() throws Exception {
        System.out.print("Title: ");       String title = scanner.nextLine().trim();
        System.out.print("Description: "); String desc  = scanner.nextLine().trim();
        System.out.print("Priority (LOW/MEDIUM/HIGH): "); String prio = scanner.nextLine().trim().toUpperCase();
        System.out.print("Deadline (yyyy-MM-ddTHH:mm): "); String dl = scanner.nextLine().trim();

        send(new Message(Message.Type.CREATE_TASK, title + "|" + desc + "|" + prio + "|" + dl));
        Message resp = (Message) in.readObject();
        System.out.println("✓ Task created — ID: " + resp.getPayload());
    }

    private void updateTask() throws Exception {
        System.out.print("Task ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("New status (TODO/IN_PROGRESS/DONE): ");
        String status = scanner.nextLine().trim().toUpperCase();
        send(new Message(Message.Type.UPDATE_TASK, id + "|" + status));
        Message resp = (Message) in.readObject();
        System.out.println("✓ " + resp.getPayload());
    }

    private void deleteTask() throws Exception {
        System.out.print("Task ID to delete: ");
        String id = scanner.nextLine().trim();
        send(new Message(Message.Type.DELETE_TASK, id));
        Message resp = (Message) in.readObject();
        System.out.println("✓ " + resp.getPayload());
    }

    // ── V2 Execution (Split-Process-Merge) ───────────────────────────────────

    private void execV2() throws Exception {
        System.out.println("\n─── Version 2: Distributed Execution ───────────");
        System.out.print("Master JAR (e.g. SplitProcessMerge.jar): ");
        String masterJar = scanner.nextLine().trim();
        System.out.print("Master options (e.g. 2 = number of slices): ");
        String masterOpts = scanner.nextLine().trim();
        System.out.print("Slave JAR (e.g. Filters.jar): ");
        String slaveJar = scanner.nextLine().trim();
        System.out.print("Slave options (e.g. gray): ");
        String slaveOpts = scanner.nextLine().trim();
        System.out.print("Input file(s) (comma-separated): ");
        String inputFiles = scanner.nextLine().trim();

        // Zip together all JARs + input files
        List<String> allFiles = new ArrayList<>();
        allFiles.add(masterJar);
        allFiles.add(slaveJar);
        Collections.addAll(allFiles, inputFiles.split(","));
        byte[] payload = zipFiles(allFiles.toArray(new String[0]));

        Message msg = new Message(Message.Type.EXEC_V2,
                masterJar + "|" + masterOpts + "|" + slaveJar + "|" + slaveOpts + "|" + inputFiles);
        msg.setData(payload);

        System.out.println("\n  [Client → Master] Submitting V2 task...");
        System.out.println("    Master JAR : " + masterJar + " (options: " + masterOpts + ")");
        System.out.println("    Slave  JAR : " + slaveJar  + " (options: " + slaveOpts + ")");
        System.out.println("    Input files: " + inputFiles);
        System.out.println("\n  ⏳ Waiting for distributed result...");

        send(msg);

        // Wait for final merged result
        Message resp = (Message) in.readObject();
        if (resp.getType() == Message.Type.EXEC_RESULT) {
            System.out.println("\n✓ " + resp.getPayload());
            if (resp.getData() != null && resp.getData().length > 0) {
                String outName = resp.getFilename() != null ? resp.getFilename() : "result_v2.bin";
                Files.write(Path.of(outName), resp.getData());
                System.out.println("  Final result saved to: " + outName);
            }
        } else {
            System.out.println("✗ Error: " + resp.getPayload());
        }
    }

    // ── Notification listener ────────────────────────────────────────────────

    private void listenNotifications() {
        while (!socket.isClosed()) {
            try {
                Message msg = (Message) in.readObject();
                if (msg.getType() == Message.Type.NOTIFY) {
                    String[] p = msg.getPayload().split("\\|");
                    System.out.println("\n🔔 NOTIFICATION — [" + p[1] + "] Task: " + p[3] + " (ID: " + p[2] + ")");
                }
            } catch (Exception ignored) { break; }
        }
    }

    // ── Utility ──────────────────────────────────────────────────────────────

    private synchronized void send(Message msg) throws IOException {
        out.writeObject(msg);
        out.flush();
    }

    private byte[] zipFiles(String... paths) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (String path : paths) {
                File f = new File(path.trim());
                if (!f.exists()) {
                    System.out.println("  Warning: file not found, skipping: " + path);
                    continue;
                }
                zos.putNextEntry(new ZipEntry(f.getName()));
                zos.write(Files.readAllBytes(f.toPath()));
                zos.closeEntry();
            }
        }
        return baos.toByteArray();
    }
}
