package com.facebook.backend.repository;

import com.facebook.backend.entity.Friendship;
import com.facebook.backend.entity.Friendship.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("SELECT f FROM Friendship f WHERE " +
            "(f.requester.id = :userId OR f.addressee.id = :userId) " +
            "AND f.status = :status")
    List<Friendship> findByUserIdAndStatus(@Param("userId") Long userId,
                                           @Param("status") FriendshipStatus status);

    @Query("SELECT f FROM Friendship f WHERE " +
            "(f.requester.id = :userId1 AND f.addressee.id = :userId2) OR " +
            "(f.requester.id = :userId2 AND f.addressee.id = :userId1)")
    Optional<Friendship> findByUsers(@Param("userId1") Long userId1,
                                     @Param("userId2") Long userId2);

    @Query("SELECT f FROM Friendship f WHERE f.addressee.id = :userId AND f.status = 'PENDING'")
    List<Friendship> findPendingRequests(@Param("userId") Long userId);
}
