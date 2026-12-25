package com.example.banque;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compte c where c.id = :id")
    Optional<Compte> findForUpdate(@Param("id") long id);

    @Query("""
            select count(c) as count, coalesce(sum(c.solde), 0) as sum,
                   coalesce(avg(c.solde), 0) as average
            from Compte c
            """)
    SoldeStats calculerStats();

    interface SoldeStats {
        long getCount();

        double getSum();

        double getAverage();
    }
}
