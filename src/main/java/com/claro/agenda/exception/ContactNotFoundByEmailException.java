package com.claro.agenda.exception;

public class ContactNotFoundByEmailException extends RuntimeException {
    
    public ContactNotFoundByEmailException(String email) {
        super("Contact not found with email: " + email);
    }
    
    public ContactNotFoundByEmailException(String email, Throwable cause) {
        super("Contact not found with email: " + email, cause);
    }
}
