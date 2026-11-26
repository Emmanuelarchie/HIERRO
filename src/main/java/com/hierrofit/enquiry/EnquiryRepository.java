package com.hierrofit.enquiry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

/**
 * Saves and finds Enquiry rows. We only write this interface: Spring Data JPA
 * creates the working code (and the SQL) automatically when the app starts.
 *
 * Extending JpaRepository<Enquiry, Long> gives us save(), findById(), findAll(),
 * delete() etc. for free. Long = the type of the id field.
 */
public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    /**
     * Enquiries whose emails haven't all gone out yet, and that haven't hit the retry limit.
     * Used by the retry job. JPQL (Java's version of SQL) works with class/field names, not table names.
     * "createdAt < :before" skips brand-new enquiries, whose first send is still in progress,
     * so the retry job never emails someone twice at the same moment.
     */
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
