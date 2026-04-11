package com.facebook.backend.service;

import com.facebook.backend.dto.request.CreateCommentRequest;
import com.facebook.backend.dto.response.CommentResponse;
import com.facebook.backend.entity.Comment;
import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.CommentRepository;
import com.facebook.backend.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private PostService postService;

    @Mock
    private UserService userService;

    @InjectMocks
    private CommentService commentService;

    private User testUser;
    private Post testPost;
    private Comment testComment;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .build();

        testPost = Post.builder()
                .id(1L)
                .author(testUser)
                .content("Test post")
                .likeCount(0)
                .commentCount(0)
                .build();

        testComment = Comment.builder()
                .id(1L)
                .post(testPost)
                .author(testUser)
                .content("Test comment")
                .build();
    }

    @Test
    void createComment_shouldCreateAndIncrementCount() {
        CreateCommentRequest request = CreateCommentRequest.builder()
                .content("Test comment")
                .build();

        when(postService.findPostById(1L)).thenReturn(testPost);
        when(userService.findUserById(1L)).thenReturn(testUser);
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);

        CommentResponse response = commentService.createComment(1L, 1L, request);

        assertThat(response.getContent()).isEqualTo("Test comment");
        assertThat(testPost.getCommentCount()).isEqualTo(1);
        verify(postRepository).save(testPost);
    }

    @Test
    void deleteComment_shouldDeleteAndDecrementCount() {
        testPost.setCommentCount(1);
        when(commentRepository.findById(1L)).thenReturn(Optional.of(testComment));

        commentService.deleteComment(1L, 1L);

        assertThat(testPost.getCommentCount()).isEqualTo(0);
        verify(commentRepository).delete(testComment);
    }

    @Test
    void deleteComment_shouldThrowWhenNotAuthor() {
        User otherUser = User.builder().id(2L).build();
        testComment.setAuthor(otherUser);
        when(commentRepository.findById(1L)).thenReturn(Optional.of(testComment));

        assertThatThrownBy(() -> commentService.deleteComment(1L, 1L))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void deleteComment_shouldThrowWhenNotFound() {
        when(commentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commentService.deleteComment(999L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
