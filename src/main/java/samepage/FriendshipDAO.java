package samepage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Database operations for directed friend requests and accepted friendships. */
public class FriendshipDAO {

    /**
     * Creates a request, or re-opens a previously declined relationship.
     * The befriends table has a composite primary key, so a declined row
     * must be updated instead of inserting a duplicate row.
     */
    public boolean sendRequest(int requesterId, int addresseeId)
            throws SQLException, ClassNotFoundException {

        if (requesterId <= 0 || addresseeId <= 0 || requesterId == addresseeId) {
            return false;
        }

        try (Connection con = DatabaseCon.getConnection()) {
            String findSql =
                    "SELECT user_id, friend_id, status FROM befriends "
                  + "WHERE (user_id = ? AND friend_id = ?) "
                  + "OR (user_id = ? AND friend_id = ?)";

            try (PreparedStatement stmt = con.prepareStatement(findSql)) {
                stmt.setInt(1, requesterId);
                stmt.setInt(2, addresseeId);
                stmt.setInt(3, addresseeId);
                stmt.setInt(4, requesterId);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String status = rs.getString("status");
                        if (!"declined".equalsIgnoreCase(status)) {
                            return false;
                        }

                        // Reuse the existing relationship row, reversing its
                        // direction when the new request goes the other way.
                        int oldRequester = rs.getInt("user_id");
                        int oldAddressee = rs.getInt("friend_id");
                        String reopenSql =
                                "UPDATE befriends SET user_id = ?, friend_id = ?, "
                              + "status = 'pending', requested_at = CURRENT_TIMESTAMP, "
                              + "responded_at = NULL WHERE user_id = ? AND friend_id = ? "
                              + "AND status = 'declined'";

                        try (PreparedStatement reopen = con.prepareStatement(reopenSql)) {
                            reopen.setInt(1, requesterId);
                            reopen.setInt(2, addresseeId);
                            reopen.setInt(3, oldRequester);
                            reopen.setInt(4, oldAddressee);
                            return reopen.executeUpdate() == 1;
                        }
                    }
                }
            }

            String insertSql =
                    "INSERT INTO befriends (user_id, friend_id, status, requested_at) "
                  + "VALUES (?, ?, 'pending', CURRENT_TIMESTAMP)";

            try (PreparedStatement stmt = con.prepareStatement(insertSql)) {
                stmt.setInt(1, requesterId);
                stmt.setInt(2, addresseeId);
                return stmt.executeUpdate() == 1;
            }
        }
    }

    /** Only the addressee can accept a pending request from the requester. */
    public boolean acceptRequest(int requesterId, int addresseeId)
            throws SQLException, ClassNotFoundException {

        String sql = "UPDATE befriends SET status = 'accepted', "
                   + "responded_at = CURRENT_TIMESTAMP "
                   + "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, requesterId);
            stmt.setInt(2, addresseeId);
            return stmt.executeUpdate() == 1;
        }
    }

    /** Only the addressee can decline a pending request from the requester. */
    public boolean rejectRequest(int requesterId, int addresseeId)
            throws SQLException, ClassNotFoundException {

        String sql = "UPDATE befriends SET status = 'declined', "
                   + "responded_at = CURRENT_TIMESTAMP "
                   + "WHERE user_id = ? AND friend_id = ? AND status = 'pending'";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, requesterId);
            stmt.setInt(2, addresseeId);
            return stmt.executeUpdate() == 1;
        }
    }

    /** Deletes an accepted relationship regardless of its stored direction. */
    public boolean removeFriend(int userId, int friendId)
            throws SQLException, ClassNotFoundException {

        String sql = "DELETE FROM befriends "
                   + "WHERE ((user_id = ? AND friend_id = ?) "
                   + "OR (user_id = ? AND friend_id = ?)) AND status = 'accepted'";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, friendId);
            stmt.setInt(3, friendId);
            stmt.setInt(4, userId);
            return stmt.executeUpdate() == 1;
        }
    }

    /** Requests waiting for this user to respond. */
    public List<Friendship> getPendingRequests(int addresseeId)
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT b.user_id, b.friend_id, b.status, b.requested_at, "
                   + "b.responded_at, u.username "
                   + "FROM befriends b JOIN `user` u ON u.user_id = b.user_id "
                   + "WHERE b.friend_id = ? AND b.status = 'pending' "
                   + "ORDER BY b.requested_at DESC";
        List<Friendship> requests = new ArrayList<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, addresseeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    requests.add(readFriendship(rs));
                }
            }
        }
        return requests;
    }

    /** Accepted relationships involving this user in either direction. */
    public List<Friendship> getFriends(int userId)
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT b.user_id, b.friend_id, b.status, b.requested_at, "
                   + "b.responded_at, u.username "
                   + "FROM befriends b JOIN `user` u "
                   + "ON u.user_id = CASE WHEN b.user_id = ? "
                   + "THEN b.friend_id ELSE b.user_id END "
                   + "WHERE (b.friend_id = ? OR b.user_id = ?) "
                   + "AND b.status = 'accepted' ORDER BY b.responded_at DESC";
        List<Friendship> friends = new ArrayList<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    friends.add(readFriendship(rs));
                }
            }
        }
        return friends;
    }

    private Friendship readFriendship(ResultSet rs) throws SQLException {
        Friendship friendship = new Friendship();
        friendship.setRequesterId(rs.getInt("user_id"));
        friendship.setAddresseeId(rs.getInt("friend_id"));
        friendship.setStatus(rs.getString("status"));
        friendship.setUsername(rs.getString("username"));
        friendship.setRequestedAt(rs.getTimestamp("requested_at"));
        friendship.setRespondedAt(rs.getTimestamp("responded_at"));
        return friendship;
    }
}
