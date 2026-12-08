package org.apache.maven.artifact.versioning;

public class InvalidVersionSpecificationException extends Exception {
    public InvalidVersionSpecificationException(String message) {
        super(message);
    }

    public InvalidVersionSpecificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
