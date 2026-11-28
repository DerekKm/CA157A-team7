package samepage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
//imports above

public class UserDAO {

    //represents one account returned by database
    public record UserAccount(
        int userId,
        String username,
        String passwordHash,
        String email,
        String displayName,
        String bio,
        String profilePictureUrl,
        String role
    ) {}

    public UserAccount findByUsername(String username)
            throws SQLException, ClassNotFoundException {
    	
    	
        String sql = 
            "SELECT user_id, username, password_hash, role " +
            "FROM user "
          + "WHERE username = ?";
       
        
        try (
            Connection con = DatabaseCon.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new UserAccount(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        null, null, null, null,
                        rs.getString("role")
                    );
                }
            }
        }

        return null;
    }
    
    public UserAccount findById(int userId) throws SQLException, ClassNotFoundException {
    	String sql = "SELECT * " +
  				 "FROM user " +
  				 "WHERE user_id = ?";
    	
    	try(Connection con = DatabaseCon.getConnection();
        	PreparedStatement stmt = con.prepareStatement(sql);)
    	{
    		stmt.setInt(1, userId);
    		
    		try(ResultSet rs = stmt.executeQuery()){
    			if(rs.next()) {
    				
    			
    			return new UserAccount(
    				userId, 
    				rs.getString("username"), 
    				rs.getString("password_hash"), 
    				rs.getString("email"), 
       				rs.getString("display_name"), 
       				rs.getString("bio"), 
       				rs.getString("profile_picture_url"), 
       				rs.getString("role")
       				);
    			}
    			return null;
    		}
    	}
    }

    public boolean register(String username, String email, String passwordHash, String displayName)
            throws SQLException, ClassNotFoundException {
    	String sql = "INSERT INTO user (username, email, password_hash, display_name) "
    				+ "VALUES (?, ?, ?, ?); ";
    	String dupeChecksql = "SELECT username, email "
    					    + "FROM user "
    					    + "WHERE username = ? OR email = ?;";
    	
    	try(Connection con = DatabaseCon.getConnection();
            PreparedStatement dupeStmt = con.prepareStatement(dupeChecksql))
        	{
        		dupeStmt.setString(1,username);
        		dupeStmt.setString(2,email);
        		
        		ResultSet dupeSet = dupeStmt.executeQuery();
    			if(dupeSet.next()) {
    				// ERROR: Duplicate found.
    				return false;
    			}
        		try(PreparedStatement stmt = con.prepareStatement(sql)){
        			stmt.setString(1, username);
        			stmt.setString(2, email);
        			stmt.setString(3, passwordHash);
        			stmt.setString(4, displayName);
        			stmt.executeUpdate();
        			return true;
        		}
        	}
    }

    public boolean updateProfile(int userId, String displayName, String email, String bio, String pictureUrl)
            throws SQLException, ClassNotFoundException {
    	String sql = "UPDATE user "
    				+ "SET display_name = ?, email = ?, bio = ?, profile_picture_url = ? "
					+ "WHERE user_id = ? ";
    	String dupeChecksql = "SELECT email "
					    	+ "FROM user "
					    	+ "WHERE email = ? AND user_id <> ?;";
	
		try(Connection con = DatabaseCon.getConnection();
	        PreparedStatement dupeStmt = con.prepareStatement(dupeChecksql))
	    	{
				dupeStmt.setString(1, email);
				dupeStmt.setInt(2, userId);
				ResultSet dupeSet = dupeStmt.executeQuery();
				if(dupeSet.next()) {
					// ERROR: Duplicate found.
					return false;
				}
	    		try(PreparedStatement stmt = con.prepareStatement(sql)){
	    			stmt.setString(1, displayName);
	    			stmt.setString(2, email);
	    			stmt.setString(3, bio);
	    			stmt.setString(4, pictureUrl);
	    			stmt.setInt(5, userId);
	    			stmt.executeUpdate();
	    			return true;
	    		}
	    }
    }
    
    // For administrators to get a list of all users.
    public List<UserAccount> getAllUsers() throws SQLException, ClassNotFoundException {
    	String sql = "SELECT * " +
 				 "FROM user; ";
   	
	   	try(Connection con = DatabaseCon.getConnection();
	       	PreparedStatement stmt = con.prepareStatement(sql);)
	   	{
	   		try(ResultSet rs = stmt.executeQuery()){
	   			ArrayList<UserAccount> accounts = new ArrayList<>();
	   			while(rs.next()) {
	   				accounts.add( new UserAccount(
	   		   			rs.getInt("user_id"), 
	   		   			rs.getString("username"), 
	   		   			"REDACTED PASSWORD HASH", 
	   		   			rs.getString("email"), 
	   	    			rs.getString("display_name"), 
	   	     			rs.getString("bio"), 
	   	     			rs.getString("profile_picture_url"), 
  		      			rs.getString("role")
	   		      		));
	   			}
	   			return accounts;
	   			
	   		}
	   	}
    }

    public boolean updateRole(int userId, String role) throws SQLException, ClassNotFoundException {
        // Global user roles are stored on the user record, not in grouprole.
        // Keep this allow-list aligned with the options in AdminServlet.
        if (role == null || !("admin".equals(role)
                || "member".equals(role)
                || "moderator".equals(role))) {
            return false;
        }

        String sql = "UPDATE user "
                   + "SET role = ? "
                   + "WHERE user_id = ? ";

        try (Connection con = DatabaseCon.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, role);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() == 1;
        }
    }
    
    
    //Deletes account, friendships, tracked media, memberships, owned groups and group content associated with that account.
    public boolean deleteAccount(int userId) throws SQLException, ClassNotFoundException {    	
    	String announcementSql = "DELETE FROM announcement "
    						   + "WHERE author_id = ?;";
    	

    	String befriendsSql = "DELETE FROM befriends "
    						+ "WHERE user_Id = ? OR friend_id = ?;";
  
    	String discussionSql = "DELETE FROM discussionthread "
    						 + "WHERE creator_id = ?;";
    	
    	String groupMembershipSql = "DELETE FROM groupmembership "
    							  + "WHERE user_id = ?;";
    	
    	String groupSql = "DELETE FROM mediagroup "
    					+ "WHERE owner_id = ?;";
    	
    	String groupRoleSql = "DELETE FROM grouprole "
    						+ "WHERE group_id = ?";
    	
    	String messageSql = "DELETE FROM message "
    					  + "WHERE author_id = ?; ";
    	
    	String tracksSql = "DELETE FROM tracks "
    					 + "WHERE owner_id = ?; ";
    	
    	String userSql = "DELETE FROM user "
				   	   + "WHERE user_id = ?;";
    	
    	String groupsOwnedSql = "SELECT group_id "
			      			  + "FROM mediagroup "
			      			  + "WHERE owner_id = ?; ";
    	
    	String threadsOwnedSql = "SELECT thread_id "
    						   + "FROM discussionthread "
    						   + "WHERE group_id = ?; ";
    	
    	String messagesOfThreadsDelete = "DELETE FROM message "
    								  + "WHERE thread_id IN (SELECT thread_id FROM discussionthread WHERE creator_id = ?); ";
    	
    	String groupCollateral = "DELETE FROM groupmembership "
    							  + "WHERE group_id = ?; ";

    	String messageCollateral = "DELETE FROM message "
    								+ "WHERE thread_id = ?; "; 
    	
    	String discussionThreadCollateral = "DELETE FROM discussionthread "
    									  + "WHERE thread_id = ?";
    	
    	String announcementCollateral = "DELETE FROM announcement "
    								  + "WHERE group_id = ?; ";
    	
    	String sharesCollateral = "DELETE FROM shares "
    							+ "WHERE group_id = ?";
    	
    	
    	try(Connection con = DatabaseCon.getConnection())
    	{
    		con.setAutoCommit(false);
    		try {
	    		//Deletes announcements authored by user.
	    		try(PreparedStatement stmt = con.prepareStatement(announcementSql);){
	    			stmt.setInt(1,userId);
	    		 	stmt.executeUpdate();
	    		 	
	    		}
			 	//Deletes friendships involving user.
	    		try(PreparedStatement stmt = con.prepareStatement(befriendsSql);){
	    			stmt.setInt(1,userId);
	    		 	stmt.setInt(2,userId);
	    		 	stmt.executeUpdate();
	    		}
			 	
			 
			 	
			 	//Removes membership of user from all groups they were a member of.
	    		try(PreparedStatement stmt = con.prepareStatement(groupMembershipSql);){
	    			stmt.setInt(1,userId);
	    			stmt.executeUpdate();
	    		}
			 	
			 	// Next section deletes groups owned by the user and removes the membership of all members
			 	// Also deletes threads, announcements, and messages from the now deleted groups.
	    		try(PreparedStatement stmt = con.prepareStatement(groupsOwnedSql);
	    			PreparedStatement threadsOwnedStmt = con.prepareStatement(threadsOwnedSql);
	    			PreparedStatement groupRolesStmt = con.prepareStatement(groupRoleSql);
	    		 	PreparedStatement innerMessageStmt = con.prepareStatement(messageCollateral);
	    		 	PreparedStatement innerThreadStmt = con.prepareStatement(discussionThreadCollateral);
	    		 	PreparedStatement groupMembershipStmt = con.prepareStatement(groupCollateral);
	   			 	PreparedStatement announcementStmt = con.prepareStatement(announcementCollateral);
	   			 	PreparedStatement sharesStmt = con.prepareStatement(sharesCollateral);){
	    			
				 	stmt.setInt(1, userId);
				 	try(ResultSet ownedGroups = stmt.executeQuery();){
					 	
					 	
					 	
					 	//Deletes everything associated with the groups owned by the user.
					 	while(ownedGroups.next()){
					 		
					 		threadsOwnedStmt.setInt(1, ownedGroups.getInt("group_id"));
					 		groupRolesStmt.setInt(1, ownedGroups.getInt("group_id"));
					 		
					 		// deleting group roles
					 		groupRolesStmt.executeUpdate();
					 		
					 		try(ResultSet associatedThreads = threadsOwnedStmt.executeQuery();){
						 	//delete threads and messages of said threads
						 		while(associatedThreads.next()) {
						 			innerMessageStmt.setInt(1, associatedThreads.getInt(1));
						 			innerThreadStmt.setInt(1, associatedThreads.getInt(1));
						 			innerMessageStmt.executeUpdate();
						 			innerThreadStmt.executeUpdate();
						 		}
					 		}		
					 		announcementStmt.setInt(1, ownedGroups.getInt("group_id"));
					 		sharesStmt.setInt(1, ownedGroups.getInt("group_id"));
					 		groupMembershipStmt.setInt(1, ownedGroups.getInt("group_id"));
					 		announcementStmt.executeUpdate();
							sharesStmt.executeUpdate();
					 		groupMembershipStmt.executeUpdate();
					 		
					 		
					 	}
				 	}
				 	//Deletes discussions created by user, and all the messages inside each.
				 	//deleting messages
				 	try(PreparedStatement innerStmt = con.prepareStatement(messagesOfThreadsDelete);){
				 		innerStmt.setInt(1, userId);
				 		innerStmt.executeUpdate();
				 	}
				 	//deleting threads
				 	try(PreparedStatement innerStmt = con.prepareStatement(discussionSql);){
				 		innerStmt.setInt(1,userId);
				 		innerStmt.executeUpdate();
				 	}
				 	//Finally deletes the groups themselves
				 	try(PreparedStatement innerStmt = con.prepareStatement(groupSql);){
					 	innerStmt.setInt(1, userId);
					 	innerStmt.executeUpdate();
				 	}
				 	
	    		}
			 	//Deletes all messages authored by the user
	    		
	    		try(PreparedStatement stmt = con.prepareStatement(messageSql);){
	    			stmt.setInt(1,userId);
			 		stmt.executeUpdate();
	    		}
			 	//Deletes all media tracking of the user.
	    		try(PreparedStatement stmt = con.prepareStatement(tracksSql);){
			 		stmt.setInt(1,userId);
			 		stmt.executeUpdate();
	    		}
	    		int rowsAffected;
			 	//Deletes the user.
	    		try(PreparedStatement stmt = con.prepareStatement(userSql);){
	    			stmt.setInt(1,userId);
			 		rowsAffected = stmt.executeUpdate();
			 		
			 		// Return false if delete does not go as expected and revert the changes.
			 		if(rowsAffected != 1) {
			 			con.rollback();
			 			return false;
			 		}
	    		}
    		}catch(SQLException e) {
    			con.rollback();
    			throw e;
    		}
    		con.commit();
    		return true;
    	}
    }
}
