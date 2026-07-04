package br.com.levimarques.banco_digital.repository;

import br.com.levimarques.banco_digital.entity.Account;
import br.com.levimarques.banco_digital.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long> {

    @Query("SELECT t FROM Transfer t " +
           "WHERE t.sourceAccount = :account OR t.destinationAccount = :account " +
           "ORDER BY t.createdAt DESC")
    List<Transfer> findByAccount(@Param("account") Account account);
}
