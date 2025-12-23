package test.railways;

import java.sql.*;

 class LiveStatus {
    int trainId, platformNo;
    String delayInfo;
    boolean cancellationFlag;

    public void updateLiveStatus() {
        try (Connection conn = DBConnection.getConnection()) {

            // Check if LiveStatus already exists for this train
            String checkSql = "SELECT live_id FROM LiveStatus WHERE train_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, trainId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Update existing live status
                String updateSql = "UPDATE LiveStatus SET delay_info = ?, platform_no = ?, cancellation_flag = ? WHERE train_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, delayInfo);
                updateStmt.setInt(2, platformNo);
                updateStmt.setBoolean(3, cancellationFlag);
                updateStmt.setInt(4, trainId);
                updateStmt.executeUpdate();
                System.out.println("Live status updated successfully!");
            } else {
                // Insert new live status
                String insertSql = "INSERT INTO LiveStatus (train_id, delay_info, platform_no, cancellation_flag) VALUES (?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, trainId);
                insertStmt.setString(2, delayInfo);
                insertStmt.setInt(3, platformNo);
                insertStmt.setBoolean(4, cancellationFlag);
                insertStmt.executeUpdate();
                System.out.println("Live status added successfully!");
            }

            // Update Train table status
            String trainStatus = cancellationFlag ? "Cancelled" : "Running";
            String trainUpdateSql = "UPDATE Train SET status = ? WHERE train_id = ?";
            PreparedStatement trainStmt = conn.prepareStatement(trainUpdateSql);
            trainStmt.setString(1, trainStatus);
            trainStmt.setInt(2, trainId);
            trainStmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
