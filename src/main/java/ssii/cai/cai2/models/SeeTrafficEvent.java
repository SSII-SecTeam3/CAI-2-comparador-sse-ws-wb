package ssii.cai.cai2.models;

public class SeeTrafficEvent {

    private final Long id;
    private final String message;
    private final long timestamp;

    public SeeTrafficEvent(Long id, String message) {
        this.id = id;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public Long getId() { return id; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }
    
    public String toSseFormat() {
        return "id:" + id + "\n" +
               "data:" + message + ";" + timestamp + "\n\n";
    }
    
}
