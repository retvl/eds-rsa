package model;

public class ServerResponse {
    private String status;
    private Object data;
    private String error;
    
    public ServerResponse(String status, Object data) {
        this.status = status;
        this.data = data;
    }
    
    public ServerResponse(String status, String error) {
        this.status = status;
        this.error = error;
    }
    
    // Getters
    public String getStatus() { return status; }
    public Object getData() { return data; }
    public String getError() { return error; }
}