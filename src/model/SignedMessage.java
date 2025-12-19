package model;

public class SignedMessage {
    private String message;
    private String signature;
    
    public SignedMessage(String message, String signature) {
        this.message = message;
        this.signature = signature;
    }
    
    public String getMessage() { return message; }
    public String getSignature() { return signature; }
}