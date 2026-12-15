package com.learning.streams.revision;

import com.learning.streams.revision.BankTransactionReconciliation.AccountReconciliation;
import com.learning.streams.revision.BankTransactionReconciliation.Transactions;
import java.util.List;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class BankTransactionReconciliation {
    static enum TransactionType {
        CREDIT,
        DEBIT
    }

    static enum TransactionStatus {
        SUCCESS,
        FAILED,
        PENDING
    }

    static record BankTransaction(
            String accountNumber, String transactionId, TransactionType type, TransactionStatus status, double amount) {
        static List<BankTransaction> getBankTransactions() {
            List<BankTransaction> transactions = List.of(
                    new BankTransaction("ACC-101", "TX-001", TransactionType.CREDIT, TransactionStatus.SUCCESS, 5000),
                    new BankTransaction("ACC-101", "TX-002", TransactionType.DEBIT, TransactionStatus.SUCCESS, 1200),
                    new BankTransaction("ACC-101", "TX-003", TransactionType.DEBIT, TransactionStatus.FAILED, 800),
                    new BankTransaction("ACC-101", "TX-004", TransactionType.CREDIT, TransactionStatus.PENDING, 2000),
                    new BankTransaction("ACC-102", "TX-005", TransactionType.CREDIT, TransactionStatus.SUCCESS, 7000),
                    new BankTransaction("ACC-102", "TX-006", TransactionType.DEBIT, TransactionStatus.SUCCESS, 1500),
                    new BankTransaction("ACC-102", "TX-007", TransactionType.CREDIT, TransactionStatus.FAILED, 1000),
                    new BankTransaction("ACC-103", "TX-008", TransactionType.DEBIT, TransactionStatus.FAILED, 600),
                    new BankTransaction("ACC-103", "TX-009", TransactionType.CREDIT, TransactionStatus.PENDING, 3000),
                    new BankTransaction("ACC-104", "TX-010", TransactionType.CREDIT, TransactionStatus.SUCCESS, 4000));
            return transactions;
        }
    }

    static record AccountReconciliation(
            long totalTransactions,
            long successfulTransactions,
            long failedTransactions,
            long pendingTransactions,
            double totalCredit,
            double totalDebit,
            double netBalanceChange) {}

    record Transactions(long total, long success, long failed) {}

    public static void main(String[] args) {
        System.out.println(generateAccountReconciliation());
    }

    static Collector<BankTransaction, ?, Long> countTransactions() {
        return Collectors.counting();
    }

    static Collector<BankTransaction, ?, Long> countTransactions(TransactionStatus transactionStatus) {
        return Collectors.filtering(transactiton -> transactiton.status == transactionStatus, Collectors.counting());
    }

    static Collector<BankTransaction, ?, Double> calculateTransactionAmount(TransactionType transactionType) {
        return Collectors.filtering(
                transaction -> transaction.type == transactionType && transaction.status == TransactionStatus.SUCCESS,
                Collectors.summingDouble(BankTransaction::amount));
    }

    static AccountReconciliation toAccountReconciliation(
            Transactions transactionDetails, Map<String, Double> transactionAmounts) {

        var total = transactionDetails.total;
        var successTransactions = transactionDetails.success;
        var failedTransactions = transactionDetails.failed;
        var pendingTransactions = total - (successTransactions + failedTransactions);
        var totalCredits = transactionAmounts.get("SUCCESSFUL_TOTAL_CREDIT_AMOUNT");
        var totalDebits = transactionAmounts.get("SUCCESSFUL_TOTAL_DEBIT_AMOUNT");
        var netBalanceChange = totalCredits - totalDebits;

        return new AccountReconciliation(
                transactionDetails.total,
                transactionDetails.success,
                failedTransactions,
                pendingTransactions,
                totalCredits,
                totalDebits,
                netBalanceChange);
    }

    static Map<String, AccountReconciliation> generateAccountReconciliation() {
        var transactions = BankTransaction.getBankTransactions();
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        BankTransaction::accountNumber,
                        Collectors.teeing(
                                Collectors.teeing(
                                        countTransactions(),
                                        Collectors.teeing(
                                                countTransactions(TransactionStatus.SUCCESS),
                                                countTransactions(TransactionStatus.FAILED),
                                                (successTransactions, failedTransactions) -> Map.of(
                                                        "SUCCESS_TRANSACTIONS",
                                                        successTransactions,
                                                        "FAILED_TRANSACTIONS",
                                                        failedTransactions)),
                                        (totalTransactions, successAndFailedTransactions) -> {
                                            var totalSuccessTransactions =
                                                    successAndFailedTransactions.get("SUCCESS_TRANSACTIONS");
                                            var totalFailedTransactions =
                                                    successAndFailedTransactions.get("FAILED_TRANSACTIONS");
                                            return new Transactions(
                                                    totalTransactions,
                                                    totalSuccessTransactions,
                                                    totalFailedTransactions);
                                        }),
                                Collectors.teeing(
                                        calculateTransactionAmount(TransactionType.CREDIT),
                                        calculateTransactionAmount(TransactionType.DEBIT),
                                        (totalCredits, totalDebits) -> Map.of(
                                                "SUCCESSFUL_TOTAL_CREDIT_AMOUNT",
                                                totalCredits,
                                                "SUCCESSFUL_TOTAL_DEBIT_AMOUNT",
                                                totalDebits)),
                                BankTransactionReconciliation::toAccountReconciliation)));
    }
}
