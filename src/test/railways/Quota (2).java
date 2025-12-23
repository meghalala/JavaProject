package test.railways;

import java.sql.*;

 class Quota {
    int quotaId, trainId, generalSeats, tatkalSeats, ladiesSeats, seniorCitizenSeats;

    public void allocateQuota() {
        String sql = "INSERT INTO Quota (train_id, general_seats, tatkal_seats, ladies_seats, senior_citizen_seats) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, trainId);
            stmt.setInt(2, generalSeats);
            stmt.setInt(3, tatkalSeats);
            stmt.setInt(4, ladiesSeats);
            stmt.setInt(5, seniorCitizenSeats);

            stmt.executeUpdate();
            System.out.println("Quota allocated successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}


// import java.sql.*;

// public class Quota {
//      int trainId;
//      int generalSeats;
//      int tatkalSeats;
//      int ladiesSeats;
//      int seniorCitizenSeats;


//     public void allocateQuota() {
//         String sql = "INSERT INTO Quota (train_id, general_seats, tatkal_seats, ladies_seats, senior_citizen_seats) VALUES (?, ?, ?, ?, ?)";
//         try (Connection conn = DBConnection.getConnection();
//              PreparedStatement ps = conn.prepareStatement(sql)) {

//             ps.setInt(1, trainId);
//             ps.setInt(2, generalSeats);
//             ps.setInt(3, tatkalSeats);
//             ps.setInt(4, ladiesSeats);
//             ps.setInt(5, seniorCitizenSeats);

//             ps.executeUpdate();
//             System.out.println("Quota allocated successfully!");
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
//     }
// }
