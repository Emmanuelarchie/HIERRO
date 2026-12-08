package com.hierrofit.suggestion;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Database access for suggestions. Spring Data JPA writes the SQL for us:
 * save(), findById(), findAll(), count()... all come for free from JpaRepository.
 */
public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {
}
