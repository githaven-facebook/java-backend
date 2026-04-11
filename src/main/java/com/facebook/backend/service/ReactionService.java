package com.facebook.backend.service;

import com.facebook.backend.dto.response.ReactionSummaryResponse;
import com.facebook.backend.entity.Post;
import com.facebook.backend.entity.Reaction;
import com.facebook.backend.entity.Reaction.ReactionType;
import com.facebook.backend.entity.User;
import com.facebook.backend.repository.ReactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReactionService {

    private final ReactionRepository reactionRepository;
    private final PostService postService;
    private final UserService userService;

    @Transactional
    public ReactionSummaryResponse react(Long postId, Long userId, ReactionType type) {
        Post post = postService.findPostById(postId);
        User user = userService.findUserById(userId);

        Optional<Reaction> existing = reactionRepository.findByPostIdAndUserId(postId, userId);

        if (existing.isPresent()) {
            Reaction reaction = existing.get();
            if (reaction.getType() == type) {
                reactionRepository.delete(reaction);
            } else {
                reaction.setType(type);
                reactionRepository.save(reaction);
            }
        } else {
            Reaction reaction = Reaction.builder()
                    .post(post)
                    .user(user)
                    .type(type)
                    .build();
            reactionRepository.save(reaction);
        }

        return buildSummary(postId, userId);
    }

    @Transactional
    public void removeReaction(Long postId, Long userId) {
        postService.findPostById(postId);
        reactionRepository.deleteByPostIdAndUserId(postId, userId);
    }

    @Transactional(readOnly = true)
    public ReactionSummaryResponse getReactionSummary(Long postId, Long userId) {
        postService.findPostById(postId);
        return buildSummary(postId, userId);
    }

    private ReactionSummaryResponse buildSummary(Long postId, Long userId) {
        List<Reaction> reactions = reactionRepository.findByPostId(postId);

        long totalCount = reactions.size();

        Map<ReactionType, Long> counts = Arrays.stream(ReactionType.values())
                .collect(Collectors.toMap(
                        t -> t,
                        t -> reactions.stream().filter(r -> r.getType() == t).count()
                ));

        ReactionType userReaction = reactions.stream()
                .filter(r -> r.getUser().getId().equals(userId))
                .map(Reaction::getType)
                .findFirst()
                .orElse(null);

        return ReactionSummaryResponse.builder()
                .totalCount(totalCount)
                .counts(counts)
                .userReaction(userReaction)
                .build();
    }
}
