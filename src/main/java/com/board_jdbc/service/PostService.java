package com.board_jdbc.service;

import com.board_jdbc.domain.Post;
import com.board_jdbc.repository.PostRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }


    public List<Post> getPost() {
        return postRepository.findAll();
    }

    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 존재하지 않습니다. id=" + id));
    }

    public void createPost(Post post) {
        post.setCreatedAt(LocalDateTime.now());
        postRepository.save(post);
    }

    public void updatePost(Long id, Post form) {

        Post post = getPost(id);

        post.setTitle(form.getTitle());
        post.setContent(form.getContent());
        post.setWriter(form.getWriter());
        post.setUpdatedAt(LocalDateTime.now());

        postRepository.update(post);
    }

    public void deletePost(Long id) {
        postRepository.delete(id);
    }
}
