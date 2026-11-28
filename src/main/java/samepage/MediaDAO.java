package samepage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MediaDAO {

    
    public List<Media> searchMedia(String query, String mediaType, String genre,
                                   String creator, String series, String year)
            throws SQLException, ClassNotFoundException {
        String sql = "SELECT * "
        		   + "FROM media "
        		   + "WHERE (? is NULL OR title LIKE ?) AND "
        		   + "(? is NULL OR media_type LIKE ? )AND "
        		   + "(? is NULL OR genre LIKE ?) AND "
        		   + "(? is NULL OR creator LIKE ?) AND "
        		   + "(? is NULL OR series LIKE ?) AND "
        		   + "(? is NULL OR release_year LIKE ?); ";

        ArrayList<Media> mediaList = new ArrayList<>();
        String titleFilter = query == null || query.isBlank()
        			  		? null : "%" + query.trim() + "%";
        
        String typeFilter = mediaType == null || mediaType.isBlank()
		  					? null : "%" + mediaType.trim() + "%";
        
        String genreFilter = genre == null || genre.isBlank()
		  					? null : "%" + genre.trim() + "%";
        
        String creatorFilter = creator == null || creator.isBlank()
		  					? null : "%" + creator.trim() + "%";
        
        String seriesFilter = series == null || series.isBlank()
							? null : "%" + series.trim() + "%";
		
        String yearFilter = year == null || year.isBlank()
							? null : "%" + year.trim() + "%";

        try (Connection connection = DatabaseCon.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, titleFilter);
            statement.setString(2, titleFilter);
            statement.setString(3, typeFilter);
            statement.setString(4, typeFilter);
            statement.setString(5, genreFilter);
            statement.setString(6, genreFilter);
            statement.setString(7, creatorFilter);
            statement.setString(8, creatorFilter);
            statement.setString(9, seriesFilter);
            statement.setString(10, seriesFilter);
            statement.setString(11, yearFilter);
            statement.setString(12, yearFilter);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    Media media = new Media(
                        results.getInt("media_id"),
                        results.getString("title"),
                        results.getString("media_type"),
                        results.getString("creator"),
                        results.getString("series"),
                        results.getString("description"),
                        results.getString("release_year"),
                        results.getString("cover_image_url"),
                        results.getInt("total_seasons"),
                        results.getString("genre")
                    );
                    mediaList.add(media);
                }
            }
        }

        return mediaList;
    }

    public List<String> getAllGenres() throws SQLException, ClassNotFoundException {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT name FROM genre ORDER BY name";

        try (Connection connection = DatabaseCon.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                genres.add(results.getString("name"));
            }
        }
        return genres;
    }

    public boolean addMedia(String title, String type, String creator, String series,
                            String description, String year, String coverUrl, int seasons, String genre)
            throws SQLException, ClassNotFoundException {
    	if(title != null && type != null && creator != null && description != null && year != null) {
    		String sql = "INSERT INTO media (title, media_type, creator, series, description, release_year, cover_image_url, total_seasons, genre) "
    				   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?); ";
    		
    		try(Connection connection = DatabaseCon.getConnection();
    		    PreparedStatement stmt = connection.prepareStatement(sql)){
    			//media_id is auto incremental.
    			stmt.setString(1,title);
    			stmt.setString(2,type);
    			stmt.setString(3,creator);
                stmt.setString(4, series);
    			stmt.setString(5,description);
    			stmt.setString(6,year);
                stmt.setString(7, coverUrl);
    			stmt.setInt(8,seasons);
    			stmt.setString(9, genre);
    			stmt.executeUpdate();
    			return true;
    		}
    	}
    	
        return false;
    }

    public boolean updateMedia(int id, String title, String type, String creator, String series,
                               String description, String year, String coverUrl, int seasons, String genre)
            throws SQLException, ClassNotFoundException {
    	if(title != null && !title.isBlank() && type != null && !type.isBlank()
                && creator != null && !creator.isBlank() && description != null
                && year != null) {
    		String sql = "UPDATE media "
    				+ 	 "SET title = ?, media_type = ?, creator = ?, series = ?, description = ?, release_year = ?, cover_image_url = ?, total_seasons = ?, genre = ? "
    				   + "WHERE media_id = ?; ";
    		
    		try(Connection connection = DatabaseCon.getConnection();
    		    PreparedStatement stmt = connection.prepareStatement(sql)){
    			stmt.setString(1,title);
    			stmt.setString(2,type);
    			stmt.setString(3,creator);
    			stmt.setString(4,series);
    			stmt.setString(5,description);
    			stmt.setString(6,year);
    			stmt.setString(7,coverUrl);
    			stmt.setInt(8,seasons);
    			stmt.setString(9, genre);
    			stmt.setInt(10, id);
    			int affectedRows = stmt.executeUpdate();
    			return affectedRows == 1;
    		}
    	}
        return false;
    }


    public boolean deleteMedia(int mediaId) throws SQLException, ClassNotFoundException {
    	String tracksSql = "DELETE FROM tracks "
    					+  "WHERE media_id = ?; ";
    	
    	String getThreadIdsSql = "SELECT thread_id "
    						   + "FROM discussionthread "
    						   + "WHERE media_id = ?";
    	
    	String messageSql = "DELETE FROM message "
    					  + "WHERE thread_id = ?; "; 
    	
    	String threadSql = "DELETE FROM discussionthread "
    					 + "WHERE media_id = ?; ";
    	
    	String sharesSql = "DELETE FROM shares "
    					 + "WHERE media_id = ?; ";
    	
    	String mediaSql = "DELETE FROM media "
    					+ "WHERE media_id = ?";
    	try(Connection con = DatabaseCon.getConnection()){
    		con.setAutoCommit(false);
    		try {
	    		//delete tracks
	    		try(PreparedStatement stmt = con.prepareStatement(tracksSql)){
	    			stmt.setInt(1, mediaId);
	    			stmt.executeUpdate();
	    		}
	        	//delete messages of discussion thread
	    		try(PreparedStatement stmt = con.prepareStatement(getThreadIdsSql)){
	    			stmt.setInt(1, mediaId);
	    			try(ResultSet rs = stmt.executeQuery();
	    				PreparedStatement innerStmt = con.prepareStatement(messageSql))
	    			{
	    				while(rs.next()) {
	    					innerStmt.setInt(1, rs.getInt("thread_id"));
	    					innerStmt.executeUpdate();
	    				}
	    			}
	    		}
	        	//delete discussion thread
	    		try(PreparedStatement stmt = con.prepareStatement(threadSql)){
	    			stmt.setInt(1, mediaId);
	    			stmt.executeUpdate();
	    		}
	        	//delete shares
	    		try(PreparedStatement stmt = con.prepareStatement(sharesSql)){
	    			stmt.setInt(1, mediaId);
	    			stmt.executeUpdate();
	    		}
	        	//delete the media itself
	    		try(PreparedStatement stmt = con.prepareStatement(mediaSql)){
	    			stmt.setInt(1, mediaId);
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
}