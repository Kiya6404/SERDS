package com.serds.util;

// Custom exception for SERDS system errors
public class SERDSException extends Exception {
    private String errorCode;

    public SERDSException(String message) {
        super(message);
        this.errorCode = "SERDS_ERROR";
    }

    public SERDSException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }

    @Override
    public String toString() { return "[" + errorCode + "] " + getMessage(); }
}
