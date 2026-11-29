package samepage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class GroupDAO {

    public record GroupInfo(
        int groupId,
        String name,
        String description
    ) {}

    // Find groups owned by or containing the user.
    public List<GroupInfo> getGroupsForUser(int userId)
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT g.group_id, g.name, g.description
            FROM mediagroup g
            WHERE g.owner_id = ?
               OR g.group_id IN (
                   SELECT gm.group_id
                   FROM groupmembership gm
                   WHERE gm.user_id = ?
               )
            ORDER BY g.name
            """;

        List<GroupInfo> groups = new ArrayList<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    groups.add(new GroupInfo(
                        rs.getInt("group_id"),
                        rs.getString("name"),
                        rs.getString("description")
                    ));
                }
            }
        }

        return groups;
    }

    // Only return groups this user is allowed to view.
    public GroupInfo getGroupForUser(int userId, int groupId)
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT g.group_id, g.name, g.description
            FROM mediagroup g
            WHERE g.group_id = ?
              AND (
                  g.owner_id = ?
                  OR g.group_id IN (
                      SELECT gm.group_id
                      FROM groupmembership gm
                      WHERE gm.user_id = ?
                  )
              )
            """;

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new GroupInfo(
                        rs.getInt("group_id"),
                        rs.getString("name"),
                        rs.getString("description")
                    );
                }
            }
        }

        return null;
    }

    // Owners can edit their group.
    // Other members need a role with can_add_media = 1.
    public boolean canEditGroupMedia(int userId, int groupId)
            throws SQLException, ClassNotFoundException {
        return hasGroupPermission(userId, groupId, "can_add_media");
    }

    public boolean canCreateThreads(int userId, int groupId)
            throws SQLException, ClassNotFoundException {
        return hasGroupPermission(userId, groupId, "can_create_threads");
    }

    public boolean canModerate(int userId, int groupId)
            throws SQLException, ClassNotFoundException {
        return hasGroupPermission(userId, groupId, "can_moderate");
    }

    public boolean canPostAnnouncements(int userId, int groupId)
            throws SQLException, ClassNotFoundException {
        return hasGroupPermission(userId, groupId, "can_post_announcements");
    }

    private boolean hasGroupPermission(
            int userId, int groupId, String permission)
            throws SQLException, ClassNotFoundException {

        String ownerSql = """
            SELECT owner_id
            FROM mediagroup
            WHERE group_id = ?
            """;

        String roleSql = """
            SELECT gr.can_add_media, gr.can_create_threads, gr.can_moderate, gr.can_manage_members, gr.can_post_announcements
            FROM groupmembership gm
            JOIN grouprole gr
              ON gm.group_id = gr.group_id
             AND gm.role_id = gr.role_id
            WHERE gm.group_id = ?
              AND gm.user_id = ?
            """;

        try (Connection con = DatabaseCon.getConnection()) {

            try (PreparedStatement ps =
                    con.prepareStatement(ownerSql)) {

                ps.setInt(1, groupId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }

                    if (rs.getInt("owner_id") == userId) {
                        return true;
                    }
                }
            }

            try (PreparedStatement ps =
                    con.prepareStatement(roleSql)) {

                ps.setInt(1, groupId);
                ps.setInt(2, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (rs.getBoolean(permission)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    // Find media currently shared with a group.
    public List<Media> getGroupMedia(int groupId)
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT m.*
            FROM media m
            JOIN shares s
              ON m.media_id = s.media_id
            WHERE s.group_id = ?
            ORDER BY m.title
            """;

        return loadMedia(sql, groupId);
    }

    // Find catalog titles not yet shared with this group.

public List<Media> getAvailableMedia(int groupId, String search)
        throws SQLException, ClassNotFoundException {

    boolean searching = search != null && !search.isBlank();

    String sql = """
        SELECT m.*
        FROM media m
        WHERE m.media_id NOT IN (
            SELECT s.media_id
            FROM shares s
            WHERE s.group_id = ?
        )
        """ +
        (searching ? """
            AND (
                m.title LIKE ?
                OR m.creator LIKE ?
                OR m.series LIKE ?
                OR m.media_type LIKE ?
            )
            """ : "") +
        """
        ORDER BY m.title
        """;

    List<Media> media = new ArrayList<>();

    try (Connection con = DatabaseCon.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, groupId);

        if (searching) {
            String pattern = "%" + search.trim() + "%";

            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
        }

        // Show 5 initially, and up to 20 after searching.
        ps.setMaxRows(searching ? 20 : 5);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                media.add(new Media(
                    rs.getInt("media_id"),
                    rs.getString("title"),
                    rs.getString("media_type"),
                    rs.getString("creator"),
                    rs.getString("series"),
                    rs.getString("description"),
                    rs.getString("release_year"),
                    rs.getString("cover_image_url"),
                    rs.getInt("total_seasons"),
                    rs.getString("genre")
                ));
            }
        }
    }

    return media;
}


    // Shared helper for reading Media objects.
    private List<Media> loadMedia(String sql, int groupId)
            throws SQLException, ClassNotFoundException {

        List<Media> media = new ArrayList<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Media item = new Media(
                        rs.getInt("media_id"),
                        rs.getString("title"),
                        rs.getString("media_type"),
                        rs.getString("creator"),
                        rs.getString("series"),
                        rs.getString("description"),
                        rs.getString("release_year"),
                        rs.getString("cover_image_url"),
                        rs.getInt("total_seasons"),
                        rs.getString("genre")
                    );

                    media.add(item);
                }
            }
        }

        return media;
    }

    // Add a media title, avoiding duplicates.
    public boolean addMedia(int userId, int groupId, int mediaId)
            throws SQLException, ClassNotFoundException {

        if (!canEditGroupMedia(userId, groupId)) {
            return false;
        }

        String checkSql = """
            SELECT media_id
            FROM shares
            WHERE group_id = ?
              AND media_id = ?
            """;

        String insertSql = """
            INSERT INTO shares
                (group_id, media_id, added_at)
            VALUES (?, ?, ?)
            """;

        try (Connection con = DatabaseCon.getConnection()) {

            // Check whether the title is already shared.
            try (PreparedStatement ps =
                    con.prepareStatement(checkSql)) {

                ps.setInt(1, groupId);
                ps.setInt(2, mediaId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // Insert only if it was not already present.
            try (PreparedStatement ps =
                    con.prepareStatement(insertSql)) {

                ps.setInt(1, groupId);
                ps.setInt(2, mediaId);
                ps.setTimestamp(3,
                    new Timestamp(System.currentTimeMillis()));

                return ps.executeUpdate() == 1;
            }
        }
    }

    // Remove a title from the group's media list.
    public boolean removeMedia(int userId, int groupId, int mediaId)
            throws SQLException, ClassNotFoundException {

        if (!canEditGroupMedia(userId, groupId)) {
            return false;
        }

        String sql = """
            DELETE FROM shares
            WHERE group_id = ?
              AND media_id = ?
            """;

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, mediaId);

            return ps.executeUpdate() == 1;
        }
    }

    // Create a group, owner role, member role,
    // and owner membership.
    public int createGroup(
            int ownerId,
            String name,
            String description)
            throws SQLException, ClassNotFoundException {

        try (Connection con = DatabaseCon.getConnection()) {

            con.setAutoCommit(false);

            try {
            	int groupId;

            	String groupSql = """
            	    INSERT INTO mediagroup
            	        (owner_id, description, name, created_at)
            	    VALUES (?, ?, ?, CURRENT_TIMESTAMP)
            	    """;

            	try (PreparedStatement ps = con.prepareStatement(
            	        groupSql,
            	        java.sql.Statement.RETURN_GENERATED_KEYS)) {

            	    ps.setInt(1, ownerId);
            	    ps.setString(2, description);
            	    ps.setString(3, name);

            	    ps.executeUpdate();

            	    try (ResultSet rs = ps.getGeneratedKeys()) {
            	        if (!rs.next()) {
            	            throw new SQLException(
            	                "Unable to retrieve new group ID."
            	            );
            	        }

            	        groupId = rs.getInt(1);
            	    }
            	}

                // Add default roles for the new group.
                String roleSql = """
                    INSERT INTO grouprole
                        (role_id, group_id, role_name,
                         can_add_media, can_create_threads,
                         can_moderate, can_manage_members,
                         can_post_announcements)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """;

                try (PreparedStatement ps =
                        con.prepareStatement(roleSql)) {

                    // Owner role.
                    ps.setInt(1, 1);
                    ps.setInt(2, groupId);
                    ps.setString(3, "Owner");

                    ps.setInt(4, 1);
                    ps.setInt(5, 1);
                    ps.setInt(6, 1);
                    ps.setInt(7, 1);
                    ps.setInt(8, 1);

                    ps.executeUpdate();

                    // Regular member role.
                    ps.setInt(1, 2);
                    ps.setInt(2, groupId);
                    ps.setString(3, "Member");

                    ps.setInt(4, 0);
                    ps.setInt(5, 1);
                    ps.setInt(6, 0);
                    ps.setInt(7, 0);
                    ps.setInt(8, 0);

                    ps.executeUpdate();
                    
                    // Moderator role.
                    ps.setInt(1, 3);
                    ps.setInt(2, groupId);
                    ps.setString(3, "Moderator");

                    ps.setInt(4, 1);
                    ps.setInt(5, 1);
                    ps.setInt(6, 1);
                    ps.setInt(7, 0);
                    ps.setInt(8, 1);

                    ps.executeUpdate();
                }

                // Register the creator as an owner member.
                String memberSql = """
                    INSERT INTO groupmembership
                        (user_id, group_id, role_id, joined_at)
                    VALUES (?, ?, ?, ?)
                    """;

                try (PreparedStatement ps =
                        con.prepareStatement(memberSql)) {

                    ps.setInt(1, ownerId);
                    ps.setInt(2, groupId);
                    ps.setInt(3, 1);
                    ps.setTimestamp(4,
                        new Timestamp(System.currentTimeMillis()));

                    ps.executeUpdate();
                }

                con.commit();

                return groupId;

            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<GroupInfo> getAllGroups() throws SQLException, ClassNotFoundException {
    	String sql = "SELECT * "
    			+ "FROM mediagroup ;";
    	ArrayList<GroupInfo> groups = new ArrayList<>();
    	try(Connection con = DatabaseCon.getConnection();
    		PreparedStatement stmt = con.prepareStatement(sql);
    		ResultSet rs = stmt.executeQuery())
    	{
    		 while (rs.next()) 
    		 {
                 groups.add(new GroupInfo(
                     rs.getInt("group_id"),
                     rs.getString("name"),
                     rs.getString("description")
                 ));
             }
    		
    	}
        return groups;
    }

    public boolean deleteGroup(int groupId) throws SQLException, ClassNotFoundException {
    	String getThreadsSql = "SELECT thread_id "
    						 + "FROM discussionthread "
    						 + "WHERE group_id = ?; ";
    	
    	String messageSql = "DELETE FROM message "
    					  + "WHERE thread_id = ?; ";
    	
    	String threadSql = "DELETE FROM discussionthread "
    					 + "WHERE group_id = ?; ";
    	
    	String sharesSql = "DELETE FROM shares "
    					 + "WHERE group_id = ?; ";
    	
    	String announcementSql = "DELETE FROM announcement "
    						   + "WHERE group_id = ?; ";
    	
    	String groupRoleSql = "DELETE FROM grouprole "
    						+ "WHERE group_id = ?; ";
    	
    	String membershipSql = "DELETE FROM groupmembership "
    						+  "WHERE group_id = ?; ";
    	
    	String groupSql = "DELETE FROM mediagroup "
    					+ "WHERE group_id = ?";
    	
    	try(Connection con = DatabaseCon.getConnection();)
    	{
    		con.setAutoCommit(false);
    		try 
    		{	
    			//Delete messages
    			try(PreparedStatement stmt = con.prepareStatement(getThreadsSql)){
    				stmt.setInt(1, groupId);
    				
    				try(ResultSet rs = stmt.executeQuery();
    					PreparedStatement innerStmt = con.prepareStatement(messageSql)){
    					while(rs.next()) {
    						innerStmt.setInt(1, rs.getInt(1));
    						innerStmt.executeUpdate();
    					}
    				}
    			}
    			
    			//Delete threads
    			try(PreparedStatement stmt = con.prepareStatement(threadSql)){
    				stmt.setInt(1, groupId);
    				stmt.executeUpdate();
    			}
    			
    			//Delete shares
    			try(PreparedStatement stmt = con.prepareStatement(sharesSql)){
    				stmt.setInt(1, groupId);
    				stmt.executeUpdate();
    			}
    			
    			//Delete Announcements
    			try(PreparedStatement stmt = con.prepareStatement(announcementSql)){
    				stmt.setInt(1, groupId);
    				stmt.executeUpdate();
    			}
    			
    			//Delete membership
    			try(PreparedStatement stmt = con.prepareStatement(membershipSql)){
    				stmt.setInt(1, groupId);
    				stmt.executeUpdate();
    			}
    			
    			//Delete roles (reordered)
    			try(PreparedStatement stmt = con.prepareStatement(groupRoleSql)){
    				stmt.setInt(1, groupId);
    				stmt.executeUpdate();
    			}
    			
    			//Delete group
    			try(PreparedStatement stmt = con.prepareStatement(groupSql)){
    				stmt.setInt(1, groupId);
    				int affectedRows = stmt.executeUpdate();
    				if(affectedRows != 1) {
    					con.rollback();
    					return false;
    				}
    			}
    			con.commit();
				return true;
    		}catch(SQLException e) {
    			con.rollback();
    			throw(e);
    		}
    	}
    }
    
 // Information about a member of a group.
    public record GroupMember(
    	int userId,
    	String username,
    	boolean owner,
    	String roleName
    ) {}

    // Check whether a user owns a group.
    public boolean isGroupOwner(int userId, int groupId)
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT 1
            FROM mediagroup
            WHERE group_id = ?
              AND owner_id = ?
            """;

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Retrieve all members, including the group owner.
    public List<GroupMember> getGroupMembers(int groupId)
            throws SQLException, ClassNotFoundException {

        String sql = """
            SELECT u.user_id, u.username, g.owner_id, gr.role_name
            FROM `user` u
            JOIN mediagroup g ON g.group_id = ?
            LEFT JOIN groupmembership gm
              ON gm.group_id = g.group_id
              AND gm.user_id = u.user_id
            LEFT JOIN grouprole gr
              ON gr.group_id = gm.group_id
              AND gr.role_id = gm.role_id
            WHERE u.user_id = g.owner_id
               OR gm.user_id IS NOT NULL
            ORDER BY u.username, gm.role_id
            """;

        java.util.Map<Integer, GroupMember> members =
            new java.util.LinkedHashMap<>();

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("user_id");

                    boolean owner =
                        id == rs.getInt("owner_id");

                    String role = rs.getString("role_name");

                    if (owner) {
                        role = "Owner";
                    } else if (role == null) {
                        role = "Member";
                    }

                    if (!members.containsKey(id)
                            || "Moderator".equals(role)) {

                        members.put(id, new GroupMember(
                            id,
                            rs.getString("username"),
                            owner,
                            role
                        ));
                    }
                }
            }
        }

        List<GroupMember> result =
            new ArrayList<>(members.values());

        result.sort(
            java.util.Comparator
                .comparing(GroupMember::owner)
                .reversed()
        );

        return result;
    }

    // Add another user to a group using their username.
    public boolean addGroupMember(
            int ownerId, int groupId, String username)
            throws SQLException, ClassNotFoundException {

        String ownerSql = """
            SELECT owner_id
            FROM mediagroup
            WHERE group_id = ?
            """;

        String userSql = """
            SELECT user_id
            FROM `user`
            WHERE username = ?
            """;

        String checkSql = """
            SELECT user_id
        	FROM groupmembership
        	WHERE group_id = ?
        	AND user_id = ?
            """;

        String roleSql = """
            SELECT role_id
            FROM grouprole
            WHERE group_id = ?
              AND role_name = 'Member'
            ORDER BY role_id
            LIMIT 1
            """;

        try (Connection con = DatabaseCon.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Only the group owner may add members.
                try (PreparedStatement ps =
                        con.prepareStatement(ownerSql)) {

                    ps.setInt(1, groupId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() ||
                                rs.getInt("owner_id") != ownerId) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Find the user by username.
                int memberId;

                try (PreparedStatement ps =
                        con.prepareStatement(userSql)) {

                    ps.setString(1, username);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        memberId = rs.getInt("user_id");
                    }
                }

                // Prevent adding the owner again.
                if (memberId == ownerId) {
                    con.rollback();
                    return false;
                }

                // Prevent duplicate membership.
                try (PreparedStatement ps =
                        con.prepareStatement(checkSql)) {

                    ps.setInt(1, groupId);
                    ps.setInt(2, memberId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Find the default Member role.
                Integer roleId = null;

                try (PreparedStatement ps =
                        con.prepareStatement(roleSql)) {

                    ps.setInt(1, groupId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            roleId = rs.getInt("role_id");
                        }
                    }
                }

                // Some existing groups in the SQL dump do not
                // have a Member role, so create one if necessary.
                if (roleId == null) {

                	String nextRoleSql = """
                			SELECT MAX(role_id)
                		    FROM grouprole
                		    WHERE group_id = ?
                		    """;

                	try (PreparedStatement ps = con.prepareStatement(nextRoleSql)) {
                		ps.setInt(1, groupId);

                		try (ResultSet rs = ps.executeQuery()) {
                			rs.next();
                		    roleId = rs.getInt(1) + 1;
                		}
                	}

                    String insertRoleSql = """
                        INSERT INTO grouprole (
                            role_id, group_id, role_name,
                            can_add_media, can_create_threads,
                            can_moderate, can_manage_members,
                            can_post_announcements
                        )
                        VALUES (?, ?, 'Member', 0, 1, 0, 0, 0)
                        """;

                    try (PreparedStatement ps =
                            con.prepareStatement(insertRoleSql)) {

                        ps.setInt(1, roleId);
                        ps.setInt(2, groupId);
                        ps.executeUpdate();
                    }
                }

                // Insert the new membership.
                String insertSql = """
                    INSERT INTO groupmembership (user_id, group_id, role_id, joined_at)
                    VALUES (?, ?, ?, CURRENT_TIMESTAMP)
                    """;

                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {

                    ps.setInt(1, memberId);
                    ps.setInt(2, groupId);
                    ps.setInt(3, roleId);

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    // Allow a non-owner member to leave a group.
    public boolean leaveGroup(int userId, int groupId)
            throws SQLException, ClassNotFoundException {

        String sql = """
            DELETE FROM groupmembership
            WHERE group_id = ?
            AND user_id = ?
            AND NOT EXISTS (
                SELECT *
                FROM mediagroup
                WHERE mediagroup.group_id = groupmembership.group_id
                AND mediagroup.owner_id = groupmembership.user_id
            )
            """;

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }
    public record UserSearchResult(
    	    int userId,
    	    String username,
    	    String displayName
    	) {}

    	public List<UserSearchResult> searchUsers(
    	        int userId, int groupId, String search)
    	        throws SQLException, ClassNotFoundException {

    	    String sql = """
    	        SELECT user_id, username, display_name
    	        FROM `user`
    	        WHERE (username LIKE ? OR display_name LIKE ?)
    	        AND user_id <> ?
    	        AND user_id NOT IN (
    	            SELECT user_id
    	            FROM groupmembership
    	            WHERE group_id = ?
    	        )
    	        ORDER BY username
    	        """;

    	    List<UserSearchResult> results = new ArrayList<>();

    	    try (Connection con = DatabaseCon.getConnection();
    	         PreparedStatement ps = con.prepareStatement(sql)) {

    	        String pattern = "%" + search + "%";

    	        ps.setString(1, pattern);
    	        ps.setString(2, pattern);
    	        ps.setInt(3, userId);
    	        ps.setInt(4, groupId);

    	        try (ResultSet rs = ps.executeQuery()) {

    	            while (rs.next()) {
    	                results.add(new UserSearchResult(
    	                    rs.getInt("user_id"),
    	                    rs.getString("username"),
    	                    rs.getString("display_name")
    	                ));
    	            }
    	        }
    	    }

    	    return results;
    	}
    	
    	public record MemberProgress(
    		    int mediaId,
    		    String username,
    		    boolean tracking,
    		    String status,
    		    Integer season,
    		    String unit
    		) {}

    		public List<MemberProgress> getGroupProgress(int groupId)
    		        throws SQLException, ClassNotFoundException {

    		    String sql = """
    		        SELECT s.media_id, u.username,
    		               t.owner_id AS tracking_owner_id,
    		               t.status, t.current_season, t.current_unit
    		        FROM shares s
    		        JOIN mediagroup g ON s.group_id = g.group_id
    		        JOIN `user` u ON (
    		            u.user_id = g.owner_id
    		            OR u.user_id IN (
    		                SELECT gm.user_id
    		                FROM groupmembership gm
    		                WHERE gm.group_id = g.group_id
    		            )
    		        )
    		        LEFT JOIN tracks t
    		            ON t.media_id = s.media_id
    		            AND t.owner_id = u.user_id
    		        WHERE s.group_id = ?
    		        ORDER BY s.media_id, u.username
    		        """;

    		    List<MemberProgress> results = new ArrayList<>();

    		    try (Connection con = DatabaseCon.getConnection();
    		         PreparedStatement ps = con.prepareStatement(sql)) {

    		        ps.setInt(1, groupId);

    		        try (ResultSet rs = ps.executeQuery()) {

    		            while (rs.next()) {
    		                results.add(new MemberProgress(
    		                    rs.getInt("media_id"),
    		                    rs.getString("username"),
    		                    rs.getObject("tracking_owner_id") != null,
    		                    rs.getString("status"),
    		                    rs.getObject("current_season", Integer.class),
    		                    rs.getString("current_unit")
    		                ));
    		            }
    		        }
    		    }

    		    return results;
    		}
    		
    		private int getOrCreateRole(
    		        Connection con, int groupId, String roleName)
    		        throws SQLException {

    		    String findSql = """
    		        SELECT role_id
    		        FROM grouprole
    		        WHERE group_id = ?
    		          AND role_name = ?
    		        ORDER BY role_id
    		        """;

    		    try (PreparedStatement ps =
    		            con.prepareStatement(findSql)) {

    		        ps.setInt(1, groupId);
    		        ps.setString(2, roleName);

    		        try (ResultSet rs = ps.executeQuery()) {

    		            if (rs.next()) {
    		                return rs.getInt("role_id");
    		            }
    		        }
    		    }

    		    // Create the role if it does not exist.
    		    String insertSql = """
    		        INSERT INTO grouprole
    		            (group_id, role_name,
    		             can_add_media, can_create_threads,
    		             can_moderate, can_manage_members,
    		             can_post_announcements)
    		        VALUES (?, ?, ?, 1, ?, 0, ?)
    		        """;

    		    int moderator =
    		        "Moderator".equals(roleName) ? 1 : 0;

    		    try (PreparedStatement ps = con.prepareStatement(
    		            insertSql,
    		            java.sql.Statement.RETURN_GENERATED_KEYS)) {

    		        ps.setInt(1, groupId);
    		        ps.setString(2, roleName);
    		        ps.setInt(3, moderator);
    		        ps.setInt(4, moderator);
    		        ps.setInt(5, moderator);

    		        ps.executeUpdate();

    		        try (ResultSet rs = ps.getGeneratedKeys()) {

    		            if (rs.next()) {
    		                return rs.getInt(1);
    		            }

    		            throw new SQLException("Could not create role.");
    		        }
    		    }
    		}
    		
    		public boolean changeMemberRole(
    		        int ownerId, int groupId,
    		        int memberId, String roleName)
    		        throws SQLException, ClassNotFoundException {

    		    if (ownerId == memberId
    		            || !isGroupOwner(ownerId, groupId)
    		            || !("Member".equals(roleName)
    		                || "Moderator".equals(roleName))) {

    		        return false;
    		    }

    		    String findSql = """
    		        SELECT joined_at
    		        FROM groupmembership
    		        WHERE group_id = ?
    		          AND user_id = ?
    		        ORDER BY joined_at
    		        """;

    		    String deleteSql = """
    		        DELETE FROM groupmembership
    		        WHERE group_id = ?
    		          AND user_id = ?
    		        """;

    		    String insertSql = """
    		        INSERT INTO groupmembership
    		            (user_id, group_id, role_id, joined_at)
    		        VALUES (?, ?, ?, ?)
    		        """;

    		    try (Connection con = DatabaseCon.getConnection()) {

    		        con.setAutoCommit(false);

    		        try {

    		            Timestamp joinedAt;

    		            // Verify that the target is an existing member.
    		            try (PreparedStatement ps =
    		                    con.prepareStatement(findSql)) {

    		                ps.setInt(1, groupId);
    		                ps.setInt(2, memberId);

    		                try (ResultSet rs = ps.executeQuery()) {

    		                    if (!rs.next()) {
    		                        con.rollback();
    		                        return false;
    		                    }

    		                    joinedAt = rs.getTimestamp("joined_at");
    		                }
    		            }

    		            int roleId =
    		                getOrCreateRole(con, groupId, roleName);

    		            // Remove the previous role assignment.
    		            try (PreparedStatement ps =
    		                    con.prepareStatement(deleteSql)) {

    		                ps.setInt(1, groupId);
    		                ps.setInt(2, memberId);

    		                ps.executeUpdate();
    		            }

    		            // Assign the new role.
    		            try (PreparedStatement ps =
    		                    con.prepareStatement(insertSql)) {

    		                ps.setInt(1, memberId);
    		                ps.setInt(2, groupId);
    		                ps.setInt(3, roleId);
    		                ps.setTimestamp(4, joinedAt);

    		                ps.executeUpdate();
    		            }

    		            con.commit();
    		            return true;

    		        } catch (SQLException | RuntimeException ex) {

    		            con.rollback();
    		            throw ex;
    		        }
    		    }
    		}
    		
    		public boolean removeGroupMember(
    		        int ownerId, int groupId, int memberId)
    		        throws SQLException, ClassNotFoundException {

    		    if (ownerId == memberId
    		            || !isGroupOwner(ownerId, groupId)) {

    		        return false;
    		    }

    		    return leaveGroup(memberId, groupId);
    		}
    		
    		public record Announcement(
    			int announcementId,
    			int authorId,
    			String username,
    			String title,
    			String content,
    			boolean pinned,
    			Timestamp createdAt
    		) {}
    		
    		public List<Announcement> getAnnouncements(int groupId)
    		        throws SQLException, ClassNotFoundException {

    		    String sql = """
    		        SELECT a.announcement_id, a.author_id,
    		               u.username, a.title, a.content,
    		               a.is_pinned, a.created_at
    		        FROM announcement a
    		        JOIN `user` u ON a.author_id = u.user_id
    		        WHERE a.group_id = ?
    		        ORDER BY a.is_pinned DESC,
    		                 a.created_at DESC,
    		                 a.announcement_id DESC
    		        """;

    		    List<Announcement> announcements = new ArrayList<>();

    		    try (Connection con = DatabaseCon.getConnection();
    		         PreparedStatement ps = con.prepareStatement(sql)) {

    		        ps.setInt(1, groupId);

    		        try (ResultSet rs = ps.executeQuery()) {

    		            while (rs.next()) {

    		                announcements.add(new Announcement(
    		                    rs.getInt("announcement_id"),
    		                    rs.getInt("author_id"),
    		                    rs.getString("username"),
    		                    rs.getString("title"),
    		                    rs.getString("content"),
    		                    rs.getBoolean("is_pinned"),
    		                    rs.getTimestamp("created_at")
    		                ));
    		            }
    		        }
    		    }

    		    return announcements;
    		}
    		
    		public boolean createAnnouncement(
    		        int userId, int groupId,
    		        String title, String content, boolean pinned)
    		        throws SQLException, ClassNotFoundException {

    		    if (!canPostAnnouncements(userId, groupId)) {
    		        return false;
    		    }

    		    String sql = """
    		        INSERT INTO announcement
    		            (group_id, author_id, title,
    		             content, is_pinned, created_at)
    		        VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
    		        """;

    		    try (Connection con = DatabaseCon.getConnection();
    		         PreparedStatement ps = con.prepareStatement(sql)) {

    		        ps.setInt(1, groupId);
    		        ps.setInt(2, userId);
    		        ps.setString(3, title);
    		        ps.setString(4, content);
    		        ps.setBoolean(5, pinned);

    		        return ps.executeUpdate() == 1;
    		    }
    		}
    		
    		public boolean deleteAnnouncement(
    		        int userId, int groupId, int announcementId)
    		        throws SQLException, ClassNotFoundException {

    		    if (!canPostAnnouncements(userId, groupId)) {
    		        return false;
    		    }

    		    boolean owner = isGroupOwner(userId, groupId);

    		    String sql = """
    		        DELETE FROM announcement
    		        WHERE announcement_id = ?
    		          AND group_id = ?
    		        """;

    		    if (!owner) {
    		        sql += " AND author_id = ?";
    		    }

    		    try (Connection con = DatabaseCon.getConnection();
    		         PreparedStatement ps = con.prepareStatement(sql)) {

    		        ps.setInt(1, announcementId);
    		        ps.setInt(2, groupId);

    		        if (!owner) {
    		            ps.setInt(3, userId);
    		        }

    		        return ps.executeUpdate() == 1;
    		    }
    		}
    
}
