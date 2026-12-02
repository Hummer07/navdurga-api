package com.navdurga.billing.repo;

import com.navdurga.billing.entity.Bill;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BillRepository extends JpaRepository<Bill, Long>, JpaSpecificationExecutor<Bill> {

    @Query("select b from Bill b left join fetch b.items where b.id = :id")
    Optional<Bill> findWithItemsById(@Param("id") Long id);
}
