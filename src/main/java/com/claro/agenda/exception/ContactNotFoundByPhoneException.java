package com.claro.agenda.exception;

public class ContactNotFoundByPhoneException extends RuntimeException {
    
    public ContactNotFoundByPhoneException(String phone) {
        super("Contact not found with phone: " + phone);
    }
    
    public ContactNotFoundByPhoneException(String phone, Throwable cause) {
        super("Contact not found with phone: " + phone, cause);
    }
}
