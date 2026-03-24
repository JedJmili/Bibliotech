package com.bibliotech.exception;

public class OutOfStockException extends RuntimeException {

    public OutOfStockException(String isbn) {
        super("Le livre avec l'ISBN " + isbn + " n'est plus en stock");
    }
}
