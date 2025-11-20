package com.board_jdbc.repository;

import com.board_jdbc.domain.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    List<Post> findAll();
    Optional<Post> findById(Long id);
    void save(Post post);
    void update(Post post);
    void delete(Long id);
}
