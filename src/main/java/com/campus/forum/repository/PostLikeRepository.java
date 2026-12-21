package com.campus.forum.repository;

import com.campus.forum.model.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    Optional<PostLike> findByPostIdAndUserId(Long postId, Long userId);

    List<PostLike> findByUserId(Long userId);

    List<PostLike> findByUserIdAndPostIdIn(Long userId, Collection<Long> postIds);

    long countByPostId(Long postId);

    void deleteByPostId(Long postId);

    void deleteByUserId(Long userId);
}
