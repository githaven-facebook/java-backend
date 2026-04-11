package com.facebook.backend.service;

import com.facebook.backend.dto.request.UpdateProfileRequest;
import com.facebook.backend.dto.response.UserResponse;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .firstName("John")
                .lastName("Doe")
                .bio("Hello world")
                .build();
    }

    @Test
    void getProfile_shouldReturnUserResponse() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserResponse response = userService.getProfile(1L);

        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getFirstName()).isEqualTo("John");
    }

    @Test
    void getProfile_shouldThrowWhenUserNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getProfile(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateProfile_shouldUpdateFields() {
        UpdateProfileRequest request = UpdateProfileRequest.builder()
                .firstName("Jane")
                .bio("Updated bio")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserResponse response = userService.updateProfile(1L, request);

        assertThat(response).isNotNull();
    }

    @Test
    void searchUsers_shouldReturnMatchingUsers() {
        when(userRepository.searchByName("John")).thenReturn(List.of(testUser));

        List<UserResponse> results = userService.searchUsers("John");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getFirstName()).isEqualTo("John");
    }
}
