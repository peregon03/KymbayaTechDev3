package com.univalle.tienda.frontend.client;

/** Error devuelto por el API Gateway (o por un microservicio a traves de el). */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
