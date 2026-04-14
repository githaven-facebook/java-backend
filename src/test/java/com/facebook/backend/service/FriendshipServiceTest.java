package com.facebook.backend.service;

import com.facebook.backend.dto.response.FriendshipResponse;
import com.facebook.backend.dto.response.UserResponse;
import com.facebook.backend.entity.Friendship;
import com.facebook.backend.entity.Friendship.FriendshipStatus;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.FriendshipRepository;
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
class FriendshipServiceTest {

    @Mock
    private FriendshipRepository friendshipRepository;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FriendshipService friendshipService;

    private User user1;
    private User user2;
    private Friendship friendship;

    @BeforeEach
    void setUp() {
        user1 = User.builder().id(1L).email("user1@test.com").firstName("User").lastName("One").build();
        user2 = User.builder().id(2L).email("user2@test.com").firstName("User").lastName("Two").build();

        friendship = Friendship.builder()
                .id(1L)
                .requester(user1)
                .addressee(user2)
                .status(FriendshipStatus.PENDING)
                .build();
    }

    @Test
    void sendFriendRequest_shouldCreatePendingRequest() {
        when(friendshipRepository.findByUsers(1L, 2L)).thenReturn(Optional.empty());
        when(userService.findUserById(1L)).thenReturn(user1);
        when(userService.findUserById(2L)).thenReturn(user2);
        when(friendshipRepository.save(any(Friendship.class))).thenReturn(friendship);

        FriendshipResponse response = friendshipService.sendFriendRequest(1L, 2L);

        assertThat(response.getStatus()).isEqualTo("PENDING");
    }

    @Test
    void sendFriendRequest_shouldThrowWhenSelfRequest() {
        assertThatThrownBy(() -> friendshipService.sendFriendRequest(1L, 1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot send friend request to yourself");
    }

    @Test
    void sendFriendRequest_shouldThrowWhenAlreadyExists() {
        when(friendshipRepository.findByUsers(1L, 2L)).thenReturn(Optional.of(friendship));

        assertThatThrownBy(() -> friendshipService.sendFriendRequest(1L, 2L))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Friend request already exists");
    }

    @Test
    void respondToRequest_shouldAcceptRequest() {
        when(friendshipRepository.findById(1L)).thenReturn(Optional.of(friendship));
        friendship.setStatus(FriendshipStatus.PENDING);
        Friendship accepted = Friendship.builder()
                .id(1L).requester(user1).addressee(user2).status(FriendshipStatus.ACCEPTED).build();
        when(friendshipRepository.save(any(Friendship.class))).thenReturn(accepted);

        FriendshipResponse response = friendshipService.respondToRequest(1L, 2L, true);

        assertThat(response.getStatus()).isEqualTo("ACCEPTED");
    }

    @Test
    void respondToRequest_shouldThrowWhenNotAddressee() {
        when(friendshipRepository.findById(1L)).thenReturn(Optional.of(friendship));

        assertThatThrownBy(() -> friendshipService.respondToRequest(1L, 1L, true))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Only the addressee can respond to this request");
    }

    @Test
    void getFriends_shouldReturnAcceptedFriends() {
        Friendship accepted = Friendship.builder()
                .id(1L).requester(user1).addressee(user2).status(FriendshipStatus.ACCEPTED).build();
        when(friendshipRepository.findByUserIdAndStatus(1L, FriendshipStatus.ACCEPTED))
                .thenReturn(List.of(accepted));

        List<UserResponse> friends = friendshipService.getFriends(1L);

        assertThat(friends).hasSize(1);
        assertThat(friends.get(0).getId()).isEqualTo(2L);
    }

    @Test
    void getFriendIds_shouldReturnFriendIdList() {
        Friendship accepted = Friendship.builder()
                .id(1L).requester(user1).addressee(user2).status(FriendshipStatus.ACCEPTED).build();
        when(friendshipRepository.findByUserIdAndStatus(1L, FriendshipStatus.ACCEPTED))
                .thenReturn(List.of(accepted));

        List<Long> ids = friendshipService.getFriendIds(1L);

        assertThat(ids).containsExactly(2L);
    }
}
