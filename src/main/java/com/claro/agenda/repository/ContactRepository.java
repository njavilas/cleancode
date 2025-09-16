package com.claro.agenda.repository;

import com.claro.agenda.entity.Contact;
import com.claro.agenda.enums.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long>, QuerydslPredicateExecutor<Contact> {
    
    List<Contact> findByStatus(ContactStatus status);
    
    Page<Contact> findByStatus(ContactStatus status, Pageable pageable);
    
    Optional<Contact> findByPhoneAndStatus(String phone, ContactStatus status);
    
    Optional<Contact> findByEmailAndStatus(String email, ContactStatus status);
    
    @Query("SELECT c FROM Contact c WHERE " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :term, '%'))) " +
           "AND c.status = :status")
    List<Contact> findByNameOrLastName(@Param("term") String term, @Param("status") ContactStatus status);
    
    long countByStatus(ContactStatus status);
}
