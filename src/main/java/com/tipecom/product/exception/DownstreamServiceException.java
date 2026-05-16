package com.tipecom.product.exception;

public class DownstreamServiceException extends RuntimeException {

    private final String serviceName;
    private final int statusCode;

    public DownstreamServiceException(String serviceName, int statusCode, String body) {
        super("[" + serviceName + "] responded with " + statusCode + ": " + body);
        this.serviceName = serviceName;
        this.statusCode = statusCode;
    }

    public String getServiceName() { return serviceName; }
    public int getStatusCode() { return statusCode; }
}
