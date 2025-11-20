package com.board_jdbc.repository;

import com.board_jdbc.domain.Post;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcPostRepository implements PostRepository {

    private final DataSource dataSource;

    public JdbcPostRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    private Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public List<Post> findAll() {
        String sql = "SELECT * FROM posts ORDER BY id DESC";

        List<Post> posts = new ArrayList<>();

        try(
            Connection connection = getConnection();
            PreparedStatement pstmt = connection.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery();
        ){
            while (rs.next()){
                Post post = new Post();
                post.setId(rs.getLong("id"));
                post.setTitle(rs.getString("title"));
                post.setContent(rs.getString("content"));
                post.setWriter(rs.getString("writer"));
                post.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                Timestamp updated = rs.getTimestamp("updated_at");
                if (updated != null) {
                    post.setUpdatedAt(updated.toLocalDateTime());
                }

                posts.add(post);
            }

            return posts;
        } catch(SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Post> findById(Long id) {
        String sql = "SELECT * FROM posts WHERE id = ?";

        try(Connection connection = getConnection();
        PreparedStatement pstmt = connection.prepareStatement(sql)
        ){
            pstmt.setLong(1,id);

            try (ResultSet rs = pstmt.executeQuery()){

                if(rs.next()){
                    Post post = new Post();
                    post.setId(rs.getLong("id"));
                    post.setTitle(rs.getString("title"));
                    post.setContent(rs.getString("content"));
                    post.setWriter(rs.getString("writer"));
                    post.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                    Timestamp updated = rs.getTimestamp("updated_at");
                    if (updated != null) {
                        post.setUpdatedAt(updated.toLocalDateTime());
                    }

                    return Optional.of(post);
                }
                return Optional.empty();
            }
        }catch(SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Post post) {
        String sql = "INSERT INTO posts (title, content, writer, created_at) VALUES (?, ?, ?, ?)";

        try(Connection connection = getConnection();
            PreparedStatement pstmt = connection.prepareStatement(sql)
        ){
            pstmt.setString(1,post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setString(3, post.getWriter());
            pstmt.setTimestamp(4,Timestamp.valueOf(post.getCreatedAt()));

            pstmt.executeUpdate();
        }catch(SQLException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Post post) {
        String sql = "UPDATE posts SET title = ?, content = ?, writer = ?, updated_at = ? WHERE id = ?";

        try(Connection connection = getConnection();
            PreparedStatement pstmt = connection.prepareStatement(sql)
        ){
            pstmt.setString(1,post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setString(3, post.getWriter());
            pstmt.setTimestamp(4,Timestamp.valueOf(post.getUpdatedAt()));
            pstmt.setLong(5,post.getId());

            pstmt.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM posts WHERE id = ?";

        try (
                Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
        ) {
            pstmt.setLong(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
