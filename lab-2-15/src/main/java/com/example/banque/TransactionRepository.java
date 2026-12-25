package com.example.banque;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @EntityGraph(attributePaths = "compte")
    List<Transaction> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "compte")
    List<Transaction> findByCompteOrderByIdAsc(Compte compte);

    @Query("""
            select count(t) as count,
                   coalesce(sum(case when t.type = DEPOT then t.montant else 0 end), 0) as sumDepots,
                   coalesce(sum(case when t.type = RETRAIT then t.montant else 0 end), 0) as sumRetraits
            from Transaction t
            """)
    TransactionStats calculerStats();

    interface TransactionStats {
        long getCount();

        BigDecimal getSumDepots();

        BigDecimal getSumRetraits();
    }
}
