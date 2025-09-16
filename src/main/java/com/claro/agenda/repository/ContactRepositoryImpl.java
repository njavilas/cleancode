package com.claro.agenda.repository;

import com.claro.agenda.entity.Contact;
import com.claro.agenda.entity.QContact;
import com.claro.agenda.enums.ContactStatus;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ContactRepositoryImpl implements ContactRepositoryCustom {
    
    private final JPAQueryFactory queryFactory;
    
    @Override
    public List<Contact> findContactsWithDynamicQuery(String name, String lastName, String phone, String email, ContactStatus status) {
        QContact contact = QContact.contact;
        BooleanBuilder builder = new BooleanBuilder();
        
        if (name != null && !name.trim().isEmpty()) {
            builder.and(contact.name.containsIgnoreCase(name));
        }
        
        if (lastName != null && !lastName.trim().isEmpty()) {
            builder.and(contact.lastName.containsIgnoreCase(lastName));
        }
        
        if (phone != null && !phone.trim().isEmpty()) {
            builder.and(contact.phone.eq(phone));
        }
        
        if (email != null && !email.trim().isEmpty()) {
            builder.and(contact.email.eq(email));
        }
        
        if (status != null) {
            builder.and(contact.status.eq(status));
        }
        
        return queryFactory
                .selectFrom(contact)
                .where(builder)
                .orderBy(contact.name.asc(), contact.lastName.asc())
                .fetch();
    }
    
    @Override
    public List<Contact> findContactsByMultipleCriteria(Predicate predicate) {
        QContact contact = QContact.contact;
        
        return queryFactory
                .selectFrom(contact)
                .where(predicate)
                .orderBy(contact.creationDate.desc())
                .fetch();
    }
    
    @Override
    public List<Contact> findContactsWithPagination(Predicate predicate, int offset, int limit) {
        QContact contact = QContact.contact;
        
        return queryFactory
                .selectFrom(contact)
                .where(predicate)
                .orderBy(contact.creationDate.desc())
                .offset(offset)
                .limit(limit)
                .fetch();
    }
    
    @Override
    public long countContactsWithCriteria(Predicate predicate) {
        QContact contact = QContact.contact;
        
        return queryFactory
                .select(contact.count())
                .from(contact)
                .where(predicate)
                .fetchOne();
    }
}
