package common;

import java.io.Serializable;

/**
 * Generic message exchanged between Master, Clients, and Slaves.
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        // Auth
        LOGIN, LOGIN_OK, LOGIN_FAIL,
        // Task management
        CREATE_TASK, TASK_CREATED, GET_TASKS, TASK_LIST, UPDATE_TASK, DELETE_TASK, NOTIFY,
        // V1 Execution (Master executes locally)
        EXEC_V1, EXEC_RESULT,
        // V2 Execution (Distributed Split-Process-Merge)
        EXEC_V2,
        // Slave ↔ Master
        SLAVE_REGISTER, SLAVE_READY,
        SLAVE_JOB,        // Master → Slave: carry slaveJar + options + subfile bytes
        SLAVE_RESULT,     // Slave → Master: carries partial result bytes
        // Error
        ERROR
    }

    private final Type type;
    private String payload;        // JSON / plain text payload
    private byte[] data;           // binary payload (file bytes)
    private String filename;       // optional filename hint

    public Message(Type type) {
        this.type = type;
    }

    public Message(Type type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    public Type getType() { return type; }
    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
    public byte[] getData() { return data; }
    public void setData(byte[] data) { this.data = data; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    @Override
    public String toString() {
        return "Message{type=" + type + ", payload='" + payload + "'}";
    }
}
