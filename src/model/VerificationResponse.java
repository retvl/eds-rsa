package model;

public class VerificationResponse {
    private boolean verified;
    private String message;
    
    public VerificationResponse(boolean verified, String message) {
        this.verified = verified;
        this.message = message;
    }
    
    public boolean isVerified() { return verified; }
    public String getMessage() { return message; }
}