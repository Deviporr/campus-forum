package com.campus.forum.service;

import com.campus.forum.dto.LikeResult;
import com.campus.forum.dto.PageResponse;
import com.campus.forum.dto.PostCreateRequest;
import com.campus.forum.dto.PostDTO;
import com.campus.forum.dto.PostSummaryDTO;
import com.campus.forum.exception.BusinessException;
import com.campus.forum.exception.ErrorCode;
import com.campus.forum.model.Category;
import com.campus.forum.model.Post;
import com.campus.forum.model.PostLike;
import com.campus.forum.model.User;
import com.campus.forum.repository.CategoryRepository;
import com.campus.forum.repository.CommentRepository;
import com.campus.forum.repository.PostLikeRepository;
import com.campus.forum.repository.PostRepository;
import com.campus.forum.repository.UserRepository;
import com.campus.forum.security.SecurityUtil;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 帖子服务
 */
@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;

    public PostService(PostRepository postRepository, UserRepository userRepository,
                       CategoryRepository categoryRepository, CommentRepository commentRepository,
                       PostLikeRepository postLikeRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
    }

    @Transactional
    public PostDTO create(Long userId, PostCreateRequest req) {
        requireCategory(req.categoryId());
        Post post = new Post();
        post.setTitle(req.title());
        post.setContent(req.content());
        post.setCategoryId(req.categoryId());
        post.setImages(joinImages(req.images()));
        post.setAuthorId(userId);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        return toPostDTO(postRepository.save(post), userId);
    }

    @Transactional
    public PostDTO get(Long postId, Long currentUserId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在"));
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);
        return toPostDTO(post, currentUserId);
    }

    @Transactional
    public PostDTO update(Long userId, Long postId, PostCreateRequest req) {
        Post post = requirePost(postId);
        requireOwnerOrAdmin(post, userId);
        requireCategory(req.categoryId());
        post.setTitle(req.title());
        post.setContent(req.content());
        post.setCategoryId(req.categoryId());
        post.setImages(joinImages(req.images()));
        post.setUpdatedAt(LocalDateTime.now());
        return toPostDTO(postRepository.save(post), userId);
    }

    @Transactional
    public void delete(Long userId, Long postId) {
        Post post = requirePost(postId);
        requireOwnerOrAdmin(post, userId);
        commentRepository.deleteByPostId(postId);
        postLikeRepository.deleteByPostId(postId);
        postRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryDTO> list(int page, int size, Long categoryId, String keyword,
                                             String sort, Long currentUserId) {
        Pageable pageable = buildPageable(page, size, sort);
        Specification<Post> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("categoryId"), categoryId));
            }
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(cb.or(cb.like(root.get("title"), like), cb.like(root.get("content"), like)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Post> postPage = postRepository.findAll(spec, pageable);
        return PageResponse.of(postPage, toSummaries(postPage.getContent(), currentUserId));
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryDTO> myPosts(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), clampSize(size),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> postPage = postRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
        return PageResponse.of(postPage, toSummaries(postPage.getContent(), userId));
    }

    @Transactional
    public LikeResult toggleLike(Long userId, Long postId) {
        Post post = requirePost(postId);
        Optional<PostLike> existing = postLikeRepository.findByPostIdAndUserId(postId, userId);
        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            postRepository.save(post);
            return new LikeResult(false, post.getLikeCount());
        }
        PostLike like = new PostLike();
        like.setPostId(postId);
        like.setUserId(userId);
        postLikeRepository.save(like);
        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);
        return new LikeResult(true, post.getLikeCount());
    }

    private Post requirePost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "帖子不存在"));
    }

    private void requireCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "板块不存在");
        }
    }

    private void requireOwnerOrAdmin(Post post, Long userId) {
        if (!post.getAuthorId().equals(userId) && !SecurityUtil.isAdmin()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作该帖子");
        }
    }

    private Pageable buildPageable(int page, int size, String sort) {
        Sort srt;
        if ("hot".equalsIgnoreCase(sort)) {
            srt = Sort.by(Sort.Direction.DESC, "likeCount").and(Sort.by(Sort.Direction.DESC, "createdAt"));
        } else {
            srt = Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return PageRequest.of(Math.max(page, 0), clampSize(size), srt);
    }

    private int clampSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }

    private PostDTO toPostDTO(Post post, Long currentUserId) {
        User author = userRepository.findById(post.getAuthorId()).orElse(null);
        Category category = categoryRepository.findById(post.getCategoryId()).orElse(null);
        boolean liked = currentUserId != null
                && postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
        boolean editable = currentUserId != null
                && (post.getAuthorId().equals(currentUserId) || SecurityUtil.isAdmin());
        return new PostDTO(
                post.getId(), post.getTitle(), post.getContent(), parseImages(post.getImages()),
                post.getCategoryId(), category == null ? null : category.getName(),
                post.getAuthorId(), author == null ? "已注销" : author.getNickname(),
                post.getLikeCount(), post.getCommentCount(), post.getViewCount(),
                liked, editable, post.getCreatedAt());
    }

    private List<PostSummaryDTO> toSummaries(List<Post> posts, Long currentUserId) {
        if (posts.isEmpty()) {
            return List.of();
        }
        Set<Long> authorIds = posts.stream().map(Post::getAuthorId).collect(Collectors.toSet());
        Set<Long> categoryIds = posts.stream().map(Post::getCategoryId).collect(Collectors.toSet());
        Map<Long, String> authorMap = userRepository.findAllById(authorIds).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname, (a, b) -> a));
        Map<Long, String> categoryMap = categoryRepository.findAllById(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
        List<Long> postIds = posts.stream().map(Post::getId).toList();
        Set<Long> likedPostIds = currentUserId == null
                ? Collections.emptySet()
                : postLikeRepository.findByUserIdAndPostIdIn(currentUserId, postIds).stream()
                        .map(PostLike::getPostId).collect(Collectors.toSet());
        return posts.stream().map(p -> new PostSummaryDTO(
                p.getId(), p.getTitle(), excerpt(p.getContent()), coverImage(p.getImages()),
                p.getCategoryId(), categoryMap.get(p.getCategoryId()),
                p.getAuthorId(), authorMap.getOrDefault(p.getAuthorId(), "已注销"),
                p.getLikeCount(), p.getCommentCount(), p.getViewCount(),
                likedPostIds.contains(p.getId()), p.getCreatedAt())).toList();
    }

    private String excerpt(String content) {
        if (content == null) {
            return "";
        }
        String flat = content.replaceAll("\\s+", " ").trim();
        return flat.length() > 80 ? flat.substring(0, 80) + "…" : flat;
    }

    private String joinImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        return String.join(",", images);
    }

    private List<String> parseImages(String images) {
        if (images == null || images.isBlank()) {
            return List.of();
        }
        return Arrays.stream(images.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    private String coverImage(String images) {
        List<String> list = parseImages(images);
        return list.isEmpty() ? null : list.get(0);
    }
}
