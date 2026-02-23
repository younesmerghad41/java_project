package common;

import java.io.*;
import java.net.Socket;

public class SlaveInfo {
    private final String id;
    private final String ipAddress;
    private final int port;
    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private boolean busy = false;

    public SlaveInfo(String id, Socket socket) throws IOException {
        this.id = id;
        this.socket = socket;
        this.ipAddress = socket.getInetAddress().getHostAddress();
        this.port = socket.getPort();
        this.out = new ObjectOutputStream(socket.getOutputStream());
        this.out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());
    }

    public String getId() { return id; }
    public String getIpAddress() { return ipAddress; }
    public int getPort() { return port; }
    public ObjectOutputStream getOut() { return out; }
    public ObjectInputStream getIn() { return in; }
    public boolean isBusy() { return busy; }
    public void setBusy(boolean busy) { this.busy = busy; }

    public synchronized void send(Message msg) throws IOException {
        out.writeObject(msg);
        out.flush();
    }

    public synchronized Message receive() throws IOException, ClassNotFoundException {
        return (Message) in.readObject();
    }

    @Override
    public String toString() {
        return String.format("Slave{id=%s, ip=%s, busy=%s}", id, ipAddress, busy);
    }
}
