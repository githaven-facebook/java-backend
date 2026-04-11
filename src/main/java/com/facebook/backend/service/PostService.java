package com.facebook.backend.service;

import com.facebook.backend.dto.request.CreatePostRequest;
import com.facebook.backend.dto.request.UpdatePostRequest;
import com.facebook.backend.dto.response.PostResponse;
import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.PostLikeRepository;
import com.facebook.backend.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final UserService userService;

    @Transactional
    public PostResponse createPost(Long userId, CreatePostRequest request) {
        User author = userService.findUserById(userId);

        Post post = Post.builder()
                .author(author)
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .build();

        post = postRepository.save(post);
        return PostResponse.from(post, false);
    }

    public PostResponse getPost(Long postId, Long currentUserId) {
        Post post = findPostById(postId);
        boolean liked = postLikeRepository.existsByPostIdAndUserId(postId, currentUserId);
        return PostResponse.from(post, liked);
    }

    @Transactional
    public PostResponse updatePost(Long postId, Long userId, UpdatePostRequest request) {
        Post post = findPostById(postId);

        if (!post.getAuthor().getId().equals(userId)) {
            throw new BadRequestException("You can only edit your own posts");
        }

        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getImageUrl() != null) {
            post.setImageUrl(request.getImageUrl());
        }

        post = postRepository.save(post);
        boolean liked = postLikeRepository.existsByPostIdAndUserId(postId, userId);
        return PostResponse.from(post, liked);
    }

    @Transactional
    public void deletePost(Long postId, Long userId) {
        Post post = findPostById(postId);

        if (!post.getAuthor().getId().equals(userId)) {
            throw new BadRequestException("You can only delete your own posts");
        }

        postRepository.delete(post);
    }

    public Page<PostResponse> getUserPosts(Long userId, Long currentUserId, Pageable pageable) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable)
                .map(post -> {
                    boolean liked = postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
                    return PostResponse.from(post, liked);
                });
    }

    public Page<PostResponse> getFeed(List<Long> friendIds, Long currentUserId, Pageable pageable) {
        List<Long> authorIds = new ArrayList<>(friendIds);
        authorIds.add(currentUserId);
        return postRepository.findByAuthorIds(authorIds, pageable)
                .map(post -> {
                    boolean liked = postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
                    return PostResponse.from(post, liked);
                });
    }

    public Page<PostResponse> getPublicFeed(Long currentUserId, Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(post -> {
                    boolean liked = postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUserId);
                    return PostResponse.from(post, liked);
                });
    }

    public Post findPostById(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
    }
}
