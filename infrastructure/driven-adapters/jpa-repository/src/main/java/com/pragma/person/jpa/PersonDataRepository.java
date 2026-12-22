package com.pragma.person.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonDataRepository extends JpaRepository<PersonData, Long> {

    Optional<PersonData> findByIdentityDocument(String identityDocument);
}
