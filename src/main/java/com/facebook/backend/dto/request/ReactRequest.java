package com.facebook.backend.dto.request;

import com.facebook.backend.entity.Reaction.ReactionType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReactRequest {

    @NotNull
    private ReactionType type;
}
