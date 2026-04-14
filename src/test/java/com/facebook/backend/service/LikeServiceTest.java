package com.facebook.backend.service;

import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.PostLike;
import com.facebook.backend.entity.User;
import com.facebook.backend.repository.PostLikeRepository;
import com.facebook.backend.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LikeServiceTest {

    @Mock
    private PostLikeRepository postLikeRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private PostService postService;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private LikeService likeService;

    private User testUser;
    private Post testPost;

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
    }

    @Test
    void toggleLike_shouldLikeWhenNotLiked() {
        when(postService.findPostById(1L)).thenReturn(testPost);
        when(userService.findUserById(1L)).thenReturn(testUser);
        when(postLikeRepository.findByPostIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        boolean result = likeService.toggleLike(1L, 1L);

        assertThat(result).isTrue();
        verify(postLikeRepository).save(any(PostLike.class));
        verify(postRepository).incrementLikeCount(1L);
    }

    @Test
    void toggleLike_shouldUnlikeWhenAlreadyLiked() {
        testPost.setLikeCount(1);
        PostLike existingLike = PostLike.builder().id(1L).post(testPost).user(testUser).build();

        when(postService.findPostById(1L)).thenReturn(testPost);
        when(userService.findUserById(1L)).thenReturn(testUser);
        when(postLikeRepository.findByPostIdAndUserId(1L, 1L)).thenReturn(Optional.of(existingLike));

        boolean result = likeService.toggleLike(1L, 1L);

        assertThat(result).isFalse();
        verify(postLikeRepository).delete(existingLike);
        verify(postRepository).decrementLikeCount(1L);
    }
}
