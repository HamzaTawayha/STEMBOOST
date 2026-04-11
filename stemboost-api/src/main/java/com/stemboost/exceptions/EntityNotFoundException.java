package com.stemboost.exceptions;

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(final String id) {
        super("Entity not found for ID " + id);
    }

    
}
