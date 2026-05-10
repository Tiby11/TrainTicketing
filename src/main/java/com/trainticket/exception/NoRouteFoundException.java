package com.trainticket.exception;

public class NoRouteFoundException extends RuntimeException {
    public NoRouteFoundException(String origin, String destination) {
        super("No route found between '" + origin + "' and '" + destination + "'. " +
              "These stations are not connected by any available train service.");
    }
}
