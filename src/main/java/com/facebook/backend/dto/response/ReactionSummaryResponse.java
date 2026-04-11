package com.facebook.backend.dto.response;

import com.facebook.backend.entity.Reaction.ReactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReactionSummaryResponse {

    private long totalCount;
    private Map<ReactionType, Long> counts;
    private ReactionType userReaction;
}
