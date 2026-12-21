package com.campus.forum.repository;

import com.campus.forum.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostIdOrderByCreatedAtAsc(Long postId);

    List<Comment> findByAuthorId(Long authorId);

    long countByAuthorId(Long authorId);

    void deleteByPostId(Long postId);

    void deleteByAuthorId(Long authorId);
}
