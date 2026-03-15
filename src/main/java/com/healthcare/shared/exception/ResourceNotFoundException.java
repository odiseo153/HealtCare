// src/main/java/com/healthcare/shared/exception/ResourceNotFoundException.java
package com.healthcare.shared.exception;

// shared/exception/ResourceNotFoundException.java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " with id " + id + " not found");
    }
}





