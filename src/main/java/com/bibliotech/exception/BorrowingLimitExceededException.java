package com.bibliotech.exception;

public class BorrowingLimitExceededException extends RuntimeException {

    public BorrowingLimitExceededException(Long userId) {
        super("L'utilisateur " + userId + " a atteint la limite de 3 emprunts en cours");
    }
}
