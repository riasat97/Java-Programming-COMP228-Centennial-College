package com.rn.week12.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.rn.week12.model.BankTransaction;

/**
 * Data Access Object for reading recent transaction history records.
 */
public class TransactionDao {

    public List<BankTransaction> findRecentByAccountId(int accountId) throws SQLException {
        String sql = "SELECT transaction_id, "
                   + "transaction_type, "
                   + "amount, balance_after, "
                   + "transaction_time "
                   + "FROM transactions "
                   + "WHERE account_id=? "
                   + "ORDER BY "
                   + "transaction_time DESC, "
                   + "transaction_id DESC LIMIT 50";

        List<BankTransaction> list = new ArrayList<>();

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, accountId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Timestamp ts = r.getTimestamp("transaction_time");
                    LocalDateTime time = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                    list.add(new BankTransaction(
                            r.getLong("transaction_id"),
                            r.getString("transaction_type"),
                            r.getBigDecimal("amount"),
                            r.getBigDecimal("balance_after"),
                            time
                    ));
                }
            }
        }
        return list;
    }
}