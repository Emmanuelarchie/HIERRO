package com.hierrofit.enquiry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    @Query("""
           select e from Enquiry e
           where (e.thankYouSent = false or e.ownerNotified = false)
             and e.emailAttempts < :maxAttempts
             and e.createdAt < :before
           order by e.createdAt
           """)
    List<Enquiry> findPendingEmails(@Param("maxAttempts") int maxAttempts,
                                    @Param("before") Instant before);
}
