package com.facebook.backend.service;

import com.facebook.backend.dto.request.CreateCommentRequest;
import com.facebook.backend.dto.response.CommentResponse;
import com.facebook.backend.entity.Comment;
import com.facebook.backend.entity.Notification.NotificationType;
import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.CommentRepository;
import com.facebook.backend.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final PostService postService;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public CommentResponse createComment(Long postId, Long userId, CreateCommentRequest request) {
        Post post = postService.findPostById(postId);
        User author = userService.findUserById(userId);

        Comment comment = Comment.builder()
                .post(post)
                .author(author)
                .content(request.getContent())
                .build();

        comment = commentRepository.save(comment);
        postRepository.incrementCommentCount(postId);

        Long authorId = post.getAuthor().getId();
        if (!authorId.equals(userId)) {
            notificationService.createNotification(
                    authorId,
                    userId,
                    NotificationType.COMMENT,
                    postId,
                    author.getFirstName() + " " + author.getLastName() + " commented on your post"
            );
        }

        return CommentResponse.from(comment);
    }

    public Page<CommentResponse> getComments(Long postId, Pageable pageable) {
        postService.findPostById(postId);
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId, pageable)
                .map(CommentResponse::from);
    }

    @Transactional
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        if (!comment.getAuthor().getId().equals(userId)) {
            throw new BadRequestException("You can only delete your own comments");
        }

        postRepository.decrementCommentCount(comment.getPost().getId());
        commentRepository.delete(comment);
    }
}
