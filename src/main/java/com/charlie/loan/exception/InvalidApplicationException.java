package com.charlie.loan.exception;

/** 輸入不合法時拋出。 */
public class InvalidApplicationException extends RuntimeException {
    public InvalidApplicationException(String message) {
        super(message);
    }
}
