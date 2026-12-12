package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LottoResultDao {

    // ==================== [4. JDBC PREPAREDSTATEMENT & TRY-WITH-RESOURCES] ====================
    public int save(int minimum, int maximum, int quantity, String formattedNumbers)
            throws SQLException {
        String sql = "INSERT INTO lotto_results "
                   + "(minimum_number, maximum_number, quantity, generated_numbers) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, minimum);
            ps.setInt(2, maximum);
            ps.setInt(3, quantity);
            ps.setString(4, formattedNumbers);

            int affected = ps.executeUpdate();
            if (affected != 1) {
                throw new SQLException("Database insert failed: no rows inserted.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            throw new SQLException("Database insert succeeded but no run_id was returned.");
        }
    }
    // ==========================================================================================
}