package tn.esprit.shopconnect.paiement.exception;

/** → 503 Service Unavailable : un autre microservice ne répond pas (circuit breaker). */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message) {
        super(message);
    }
}
