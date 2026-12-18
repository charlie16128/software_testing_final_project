package com.charlie.loan.exception;

/** 輸入不合法時拋出。 */
public class InvalidApplicationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public InvalidApplicationException(String message) {
        super(message);
    }
}
