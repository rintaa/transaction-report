package com.transactionreport.transacation_service.repository;

import com.transactionreport.transacation_service.dto.SummaryDto;
import com.transactionreport.transacation_service.dto.TransactionDto;
import com.transactionreport.transacation_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query(value = """
            WITH ordered_trx AS (
                SELECT
                    t.id,
                    t.reference_no,
                    a.account_number,
                    a.customer_name,
                    t.transaction_date,
                    t.transaction_type,
                    t.category,
                    t.description,
                    t.amount,
                    t.status,
                    a.opening_balance + SUM(
                        CASE
                            WHEN t.status = 'SUCCESS' AND t.transaction_type = 'CREDIT' THEN t.amount
                            WHEN t.status = 'SUCCESS' AND t.transaction_type = 'DEBIT' THEN -t.amount
                            ELSE 0
                        END
                    ) OVER (
                        PARTITION BY a.id
                        ORDER BY t.transaction_date ASC, t.id ASC
                    ) AS running_balance
                FROM transactions t
                JOIN accounts a ON a.id = t.account_id
            )
            SELECT
                reference_no AS "referenceNo",
                account_number AS "accountNumber",
                customer_name AS "customerName",
                transaction_date AS "transactionDate",
                transaction_type AS "transactionType",
                category AS "category",
                description AS "description",
                amount AS "amount",
                status AS "status",
                running_balance AS "runningBalance"
            FROM ordered_trx
            WHERE (:accountNumber = '' OR account_number = :accountNumber)
              AND (:referenceNo = '' OR LOWER(reference_no) LIKE LOWER('%' || :referenceNo || '%'))
              AND (:type = '' OR transaction_type = :type)
              AND (:category = '' OR category = :category)
              AND (:status = '' OR status = :status)
              AND transaction_date BETWEEN :startDate AND :endDate
            ORDER BY
                CASE WHEN :sortBy = 'amount' AND :sortOrder = 'asc' THEN amount END ASC,
                CASE WHEN :sortBy = 'amount' AND :sortOrder = 'desc' THEN amount END DESC,
                CASE WHEN :sortBy = 'referenceNo' AND :sortOrder = 'asc' THEN reference_no END ASC,
                CASE WHEN :sortBy = 'referenceNo' AND :sortOrder = 'desc' THEN reference_no END DESC,
                CASE WHEN :sortBy = 'transactionDate' AND :sortOrder = 'asc' THEN transaction_date END ASC,
                CASE WHEN :sortBy = 'transactionDate' AND :sortOrder = 'desc' THEN transaction_date END DESC,
                id ASC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<TransactionDto> findTransactions(
            @Param("accountNumber") String accountNumber,
            @Param("referenceNo") String referenceNo,
            @Param("type") String type,
            @Param("category") String category,
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query(value = """
            SELECT COUNT(t.id)
            FROM transactions t
            JOIN accounts a ON a.id = t.account_id
            WHERE (:accountNumber = '' OR a.account_number = :accountNumber)
              AND (:referenceNo = '' OR LOWER(t.reference_no) LIKE LOWER('%' || :referenceNo || '%'))
              AND (:type = '' OR t.transaction_type = :type)
              AND (:category = '' OR t.category = :category)
              AND (:status = '' OR t.status = :status)
              AND t.transaction_date BETWEEN :startDate AND :endDate
            """, nativeQuery = true)
    long countTransactions(
            @Param("accountNumber") String accountNumber,
            @Param("referenceNo") String referenceNo,
            @Param("type") String type,
            @Param("category") String category,
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query(value = """
            SELECT
                t.category AS "category",
                COUNT(t.id) AS "totalCount",
                SUM(CASE WHEN t.transaction_type = 'CREDIT' THEN t.amount ELSE 0 END) AS "totalCredit",
                SUM(CASE WHEN t.transaction_type = 'DEBIT' THEN t.amount ELSE 0 END) AS "totalDebit"
            FROM transactions t
            JOIN accounts a ON a.id = t.account_id
            WHERE (:accountNumber = '' OR a.account_number = :accountNumber)
              AND (:referenceNo = '' OR LOWER(t.reference_no) LIKE LOWER('%' || :referenceNo || '%'))
              AND (:type = '' OR t.transaction_type = :type)
              AND (:category = '' OR t.category = :category)
              AND (:status = '' OR t.status = :status)
              AND t.status = 'SUCCESS'
              AND t.transaction_date BETWEEN :startDate AND :endDate
            GROUP BY t.category
            ORDER BY COUNT(t.id) DESC
            """, nativeQuery = true)
    List<SummaryDto> findSummary(
            @Param("accountNumber") String accountNumber,
            @Param("referenceNo") String referenceNo,
            @Param("type") String type,
            @Param("category") String category,
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}