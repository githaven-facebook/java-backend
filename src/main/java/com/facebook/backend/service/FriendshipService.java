package com.facebook.backend.service;

import com.facebook.backend.dto.response.FriendshipResponse;
import com.facebook.backend.dto.response.UserResponse;
import com.facebook.backend.entity.Friendship;
import com.facebook.backend.entity.Friendship.FriendshipStatus;
import com.facebook.backend.entity.Notification.NotificationType;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.FriendshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public FriendshipResponse sendFriendRequest(Long requesterId, Long addresseeId) {
        if (requesterId.equals(addresseeId)) {
            throw new BadRequestException("Cannot send friend request to yourself");
        }

        friendshipRepository.findByUsers(requesterId, addresseeId)
                .ifPresent(f -> {
                    throw new BadRequestException("Friend request already exists");
                });

        User requester = userService.findUserById(requesterId);
        User addressee = userService.findUserById(addresseeId);

        Friendship friendship = Friendship.builder()
                .requester(requester)
                .addressee(addressee)
                .build();

        friendship = friendshipRepository.save(friendship);

        notificationService.createNotification(
                addresseeId,
                requesterId,
                NotificationType.FRIEND_REQUEST,
                friendship.getId(),
                requester.getFirstName() + " " + requester.getLastName() + " sent you a friend request"
        );

        return FriendshipResponse.from(friendship);
    }

    @Transactional
    public FriendshipResponse respondToRequest(Long friendshipId, Long userId, boolean accept) {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendship.getAddressee().getId().equals(userId)) {
            throw new BadRequestException("Only the addressee can respond to this request");
        }

        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            throw new BadRequestException("This request has already been responded to");
        }

        friendship.setStatus(accept ? FriendshipStatus.ACCEPTED : FriendshipStatus.REJECTED);
        friendship = friendshipRepository.save(friendship);

        if (accept) {
            User addressee = friendship.getAddressee();
            notificationService.createNotification(
                    friendship.getRequester().getId(),
                    userId,
                    NotificationType.FRIEND_ACCEPT,
                    friendship.getId(),
                    addressee.getFirstName() + " " + addressee.getLastName() + " accepted your friend request"
            );
        }

        return FriendshipResponse.from(friendship);
    }

    public List<UserResponse> getFriends(Long userId) {
        List<Friendship> friendships = friendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED);

        return friendships.stream()
                .map(f -> {
                    User friend = f.getRequester().getId().equals(userId) ? f.getAddressee() : f.getRequester();
                    return UserResponse.from(friend);
                })
                .collect(Collectors.toList());
    }

    public List<Long> getFriendIds(Long userId) {
        List<Friendship> friendships = friendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED);
        List<Long> friendIds = new ArrayList<>();
        for (Friendship f : friendships) {
            if (f.getRequester().getId().equals(userId)) {
                friendIds.add(f.getAddressee().getId());
            } else {
                friendIds.add(f.getRequester().getId());
            }
        }
        return friendIds;
    }

    public List<FriendshipResponse> getPendingRequests(Long userId) {
        return friendshipRepository.findPendingRequests(userId).stream()
                .map(FriendshipResponse::from)
                .collect(Collectors.toList());
    }
}
