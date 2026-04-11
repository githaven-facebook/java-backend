package com.facebook.backend.dto.response;

import com.facebook.backend.entity.Friendship;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendshipResponse {

    private Long id;
    private UserResponse requester;
    private UserResponse addressee;
    private String status;
    private LocalDateTime createdAt;

    public static FriendshipResponse from(Friendship friendship) {
        return FriendshipResponse.builder()
                .id(friendship.getId())
                .requester(UserResponse.from(friendship.getRequester()))
                .addressee(UserResponse.from(friendship.getAddressee()))
                .status(friendship.getStatus().name())
                .createdAt(friendship.getCreatedAt())
                .build();
    }
}
