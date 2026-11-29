package samepage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiscussionDAO {

    public record Progress(int season, int unit, String status) {}

    public List<DiscussionThread> getThreadsForGroup(int groupId)
            throws SQLException, ClassNotFoundException {

        String sql =
            "SELECT d.*, u.username " +
            "FROM discussionthread d " +
            "JOIN user u ON d.creator_id = u.user_id " +
            "WHERE d.group_id = ? " +
            "ORDER BY d.thread_id DESC";

        List<DiscussionThread> threads = new ArrayList<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    threads.add(new DiscussionThread(
                        rs.getInt("thread_id"),
                        rs.getInt("group_id"),
                        rs.getInt("media_id"),
                        rs.getString("title"),
                        rs.getInt("creator_id"),
                        rs.getString("username"),
                        rs.getString("topic"),
                        rs.getBoolean("is_spoiler"),
                        (Integer) rs.getObject("spoiler_season"),
                        rs.getString("spoiler_unit")
                    ));
                }
            }
        }

        return threads;
    }

    public List<DiscussionThread> getThreadsForGroup(int groupId, int mediaId)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT d.*, u.username FROM discussionthread d " +
                     "JOIN user u ON d.creator_id = u.user_id " +
                     "WHERE d.group_id = ? AND d.media_id = ? " +
                     "ORDER BY d.thread_id DESC";
        List<DiscussionThread> threads = new ArrayList<>();
        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setInt(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) threads.add(threadFrom(rs));
            }
        }
        return threads;
    }

    public DiscussionThread getThread(int threadId)
            throws SQLException, ClassNotFoundException {

        String sql =
            "SELECT d.*, u.username " +
            "FROM discussionthread d " +
            "JOIN user u ON d.creator_id = u.user_id " +
            "WHERE d.thread_id = ?";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, threadId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DiscussionThread(
                        rs.getInt("thread_id"),
                        rs.getInt("group_id"),
                        rs.getInt("media_id"),
                        rs.getString("title"),
                        rs.getInt("creator_id"),
                        rs.getString("username"),
                        rs.getString("topic"),
                        rs.getBoolean("is_spoiler"),
                        (Integer) rs.getObject("spoiler_season"),
                        rs.getString("spoiler_unit")
                    );
                }
            }
        }

        return null;
    }

    public DiscussionThread getThread(int threadId, int groupId)
            throws SQLException, ClassNotFoundException {
        String sql =
            "SELECT d.*, u.username FROM discussionthread d " +
            "JOIN user u ON d.creator_id = u.user_id " +
            "WHERE d.thread_id = ? AND d.group_id = ?";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, threadId);
            ps.setInt(2, groupId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return threadFrom(rs);
                }
            }
        }
        return null;
    }

    private DiscussionThread threadFrom(ResultSet rs) throws SQLException {
        return new DiscussionThread(
            rs.getInt("thread_id"), rs.getInt("group_id"),
            rs.getInt("media_id"), rs.getString("title"),
            rs.getInt("creator_id"), rs.getString("username"),
            rs.getString("topic"), rs.getBoolean("is_spoiler"),
            (Integer) rs.getObject("spoiler_season"),
            rs.getString("spoiler_unit"));
    }

    public List<DiscussionMessage> getMessages(int threadId)
            throws SQLException, ClassNotFoundException {

        String sql =
            "SELECT m.*, u.username " +
            "FROM message m " +
            "JOIN user u ON m.author_id = u.user_id " +
            "WHERE m.thread_id = ? " +
            "ORDER BY m.created_at ASC";

        List<DiscussionMessage> messages = new ArrayList<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, threadId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(new DiscussionMessage(
                        rs.getInt("message_id"),
                        rs.getInt("thread_id"),
                        rs.getInt("author_id"),
                        rs.getString("username"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at"),
                        rs.getBoolean("is_hidden"),
                        (Integer) rs.getObject("spoiler_season"),
                        rs.getString("spoiler_unit")
                    ));
                }
            }
        }

        return messages;
    }

    public DiscussionMessage getMessage(int messageId)
            throws SQLException, ClassNotFoundException {
        String sql =
            "SELECT m.*, u.username FROM message m " +
            "JOIN user u ON m.author_id = u.user_id " +
            "WHERE m.message_id = ?";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, messageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new DiscussionMessage(
                        rs.getInt("message_id"), rs.getInt("thread_id"),
                        rs.getInt("author_id"), rs.getString("username"),
                        rs.getString("content"), rs.getTimestamp("created_at"),
                        rs.getBoolean("is_hidden"),
                        (Integer) rs.getObject("spoiler_season"),
                        rs.getString("spoiler_unit"));
                }
            }
        }
        return null;
    }

    public boolean mediaBelongsToGroup(int groupId, int mediaId)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT 1 FROM shares WHERE group_id = ? AND media_id = ?";
        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, groupId);
            ps.setInt(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Progress getProgress(int userId, int mediaId)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT current_season, current_unit, status FROM tracks " +
                     "WHERE owner_id = ? AND media_id = ?";
        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, mediaId);
            try (ResultSet rs = ps.executeQuery()) {
            	if (rs.next()) {

            	    int season = rs.getInt("current_season");

            	    if (rs.wasNull()) {
            	        season = -1;
            	    }

            	    int unit = -1;
            	    String currentUnit = rs.getString("current_unit");

            	    if (currentUnit != null) {
            	        try {
            	            unit = Integer.parseInt(currentUnit.trim());
            	        } catch (NumberFormatException ignored) {
            	            unit = -1;
            	        }
            	    }

            	    return new Progress(
            	        season,
            	        unit,
            	        rs.getString("status")
            	    );
            	}
            }
        }
        return new Progress(-1, -1, null);
    }

    public boolean createThread(
            int groupId,
            int mediaId,
            int creatorId,
            String title,
            String topic,
            boolean spoiler,
            Integer spoilerSeason,
            String spoilerUnit)
            throws SQLException, ClassNotFoundException {

        String sql =
            "INSERT INTO discussionthread " +
            "(group_id, media_id, title, creator_id, topic, " +
            "is_spoiler, spoiler_season, spoiler_unit) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, mediaId);
            ps.setString(3, title);
            ps.setInt(4, creatorId);
            ps.setString(5, topic);
            ps.setBoolean(6, spoiler);

            if (spoilerSeason == null) {
                ps.setNull(7, java.sql.Types.INTEGER);
            } else {
                ps.setInt(7, spoilerSeason);
            }

            ps.setString(8, spoilerUnit);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean createMessage(
            int threadId,
            int authorId,
            String content,
            Integer spoilerSeason,
            String spoilerUnit)
            throws SQLException, ClassNotFoundException {

        String sql =
            "INSERT INTO message " +
            "(thread_id, author_id, content, created_at, " +
            "spoiler_season, spoiler_unit, is_hidden) " +
            "VALUES (?, ?, ?, NOW(), ?, ?, 0)";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, threadId);
            ps.setInt(2, authorId);
            ps.setString(3, content);

            if (spoilerSeason == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, spoilerSeason);
            }

            ps.setString(5, spoilerUnit);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteThread(int threadId)
            throws SQLException, ClassNotFoundException {

        String deleteMessages =
            "DELETE FROM message WHERE thread_id = ?";

        String deleteThread =
            "DELETE FROM discussionthread WHERE thread_id = ?";

        try (Connection con = DatabaseCon.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(deleteMessages)) {
                    ps.setInt(1, threadId);
                    ps.executeUpdate();
                }
                boolean deleted;
                try (PreparedStatement ps = con.prepareStatement(deleteThread)) {
                    ps.setInt(1, threadId);
                    deleted = ps.executeUpdate() == 1;
                }
                con.commit();
                return deleted;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public boolean deleteMessage(int messageId)
            throws SQLException, ClassNotFoundException {

        String sql =
            "DELETE FROM message WHERE message_id = ?";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, messageId);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean hideMessage(int messageId, int moderatorId)
            throws SQLException, ClassNotFoundException {

        String sql =
            "UPDATE message SET is_hidden = 1, hidden_by = ? " +
            "WHERE message_id = ?";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, moderatorId);
            ps.setInt(2, messageId);

            return ps.executeUpdate() == 1;
        }
    }
}
