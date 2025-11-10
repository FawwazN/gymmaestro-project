package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.entity.TransactionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionDetailRepository extends JpaRepository<TransactionDetail, Integer> {
    List<TransactionDetail> findByTransactionId(Integer transactionId);
    List<TransactionDetail> findAllByTransaction(Transaction transaction);
    List<TransactionDetail> findAllBySession(Session session);

}

