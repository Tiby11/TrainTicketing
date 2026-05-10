package com.trainticket.exception;

public class OverbookingException extends RuntimeException {
    public OverbookingException(String trainNumber, int requested, int available) {
        super("Cannot book " + requested + " ticket(s) on train " + trainNumber +
              ". Only " + available + " seat(s) available.");
    }
}
