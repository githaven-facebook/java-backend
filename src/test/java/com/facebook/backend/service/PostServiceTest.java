package com.facebook.backend.service;

import com.facebook.backend.dto.request.CreatePostRequest;
import com.facebook.backend.dto.response.PostResponse;
import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.PostLikeRepository;
import com.facebook.backend.repository.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private PostLikeRepository postLikeRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private PostService postService;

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
                .content("Hello world!")
                .likeCount(0)
                .commentCount(0)
                .build();
    }

    @Test
    void createPost_shouldCreateAndReturnPost() {
        CreatePostRequest request = CreatePostRequest.builder()
                .content("Hello world!")
                .build();

        when(userService.findUserById(1L)).thenReturn(testUser);
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponse response = postService.createPost(1L, request);

        assertThat(response.getContent()).isEqualTo("Hello world!");
        assertThat(response.getAuthor().getId()).isEqualTo(1L);
    }

    @Test
    void getPost_shouldReturnPostWithLikeStatus() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));
        when(postLikeRepository.existsByPostIdAndUserId(1L, 1L)).thenReturn(true);

        PostResponse response = postService.getPost(1L, 1L);

        assertThat(response.getLikedByMe()).isTrue();
    }

    @Test
    void getPost_shouldThrowWhenNotFound() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.getPost(999L, 1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deletePost_shouldThrowWhenNotAuthor() {
        User otherUser = User.builder().id(2L).build();
        testPost.setAuthor(otherUser);

        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        assertThatThrownBy(() -> postService.deletePost(1L, 1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("You can only delete your own posts");
    }

    @Test
    void deletePost_shouldDeleteWhenAuthor() {
        when(postRepository.findById(1L)).thenReturn(Optional.of(testPost));

        postService.deletePost(1L, 1L);

        verify(postRepository).delete(testPost);
    }

    @Test
    void getPublicFeed_shouldReturnPaginatedPosts() {
        Page<Post> postPage = new PageImpl<>(List.of(testPost));
        when(postRepository.findAllByOrderByCreatedAtDesc(any(PageRequest.class))).thenReturn(postPage);
        when(postLikeRepository.existsByPostIdAndUserId(anyLong(), anyLong())).thenReturn(false);

        Page<PostResponse> feed = postService.getPublicFeed(1L, PageRequest.of(0, 20));

        assertThat(feed.getContent()).hasSize(1);
    }
}
