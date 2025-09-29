package org.example.apprrhh.notificacion.infrastructure;

import lombok.Getter;

@Getter
public class RateLimitExceededException extends RuntimeException {
    private final String limitType;
    private final int remainingRequests;

    public RateLimitExceededException(String limitType, int remainingRequests) {
        super("Rate limit exceeded for " + limitType + ". Remaining: " + remainingRequests);
        this.limitType = limitType;
        this.remainingRequests = remainingRequests;
    }

}
