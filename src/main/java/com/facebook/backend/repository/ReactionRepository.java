package com.facebook.backend.repository;

import com.facebook.backend.entity.Reaction;
import com.facebook.backend.entity.Reaction.ReactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, Long> {

    Optional<Reaction> findByPostIdAndUserId(Long postId, Long userId);

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    long countByPostId(Long postId);

    long countByPostIdAndType(Long postId, ReactionType type);

    List<Reaction> findByPostId(Long postId);

    void deleteByPostIdAndUserId(Long postId, Long userId);
}
