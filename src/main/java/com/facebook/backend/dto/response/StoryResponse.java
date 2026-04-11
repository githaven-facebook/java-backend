package com.facebook.backend.dto.response;

import com.facebook.backend.entity.Story;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoryResponse {

    private Long id;
    private UserResponse author;
    private String content;
    private String imageUrl;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;

    public static StoryResponse from(Story story) {
        return StoryResponse.builder()
                .id(story.getId())
                .author(UserResponse.from(story.getAuthor()))
                .content(story.getContent())
                .imageUrl(story.getImageUrl())
                .expiresAt(story.getExpiresAt())
                .createdAt(story.getCreatedAt())
                .build();
    }
}
