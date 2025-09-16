package com.claro.agenda.repository;

import com.claro.agenda.entity.Contact;
import com.claro.agenda.enums.ContactStatus;
import com.querydsl.core.types.Predicate;

import java.util.List;

public interface ContactRepositoryCustom {
    
    List<Contact> findContactsWithDynamicQuery(String name, String lastName, String phone, String email, ContactStatus status);
    
    List<Contact> findContactsByMultipleCriteria(Predicate predicate);
    
    List<Contact> findContactsWithPagination(Predicate predicate, int offset, int limit);
    
    long countContactsWithCriteria(Predicate predicate);
}
