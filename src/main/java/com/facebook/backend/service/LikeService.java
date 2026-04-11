package com.facebook.backend.service;

import com.facebook.backend.entity.Notification.NotificationType;
import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.PostLike;
import com.facebook.backend.entity.User;
import com.facebook.backend.repository.PostLikeRepository;
import com.facebook.backend.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final PostService postService;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public boolean toggleLike(Long postId, Long userId) {
        Post post = postService.findPostById(postId);
        User user = userService.findUserById(userId);

        Optional<PostLike> existingLike = postLikeRepository.findByPostIdAndUserId(postId, userId);

        if (existingLike.isPresent()) {
            postLikeRepository.delete(existingLike.get());
            postRepository.decrementLikeCount(postId);
            return false;
        } else {
            PostLike like = PostLike.builder()
                    .post(post)
                    .user(user)
                    .build();
            postLikeRepository.save(like);
            postRepository.incrementLikeCount(postId);

            Long authorId = post.getAuthor().getId();
            if (!authorId.equals(userId)) {
                notificationService.createNotification(
                        authorId,
                        userId,
                        NotificationType.LIKE,
                        postId,
                        user.getFirstName() + " " + user.getLastName() + " liked your post"
                );
            }

            return true;
        }
    }
}
