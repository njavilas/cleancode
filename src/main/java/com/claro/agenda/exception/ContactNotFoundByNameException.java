package com.claro.agenda.exception;

public class ContactNotFoundByNameException extends RuntimeException {
    
    public ContactNotFoundByNameException(String name) {
        super("Contact not found with name: " + name);
    }
    
    public ContactNotFoundByNameException(String name, Throwable cause) {
        super("Contact not found with name: " + name, cause);
    }
}
