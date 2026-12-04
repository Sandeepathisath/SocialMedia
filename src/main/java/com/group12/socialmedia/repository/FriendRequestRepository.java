package com.group12.socialmedia.repository;

import com.group12.socialmedia.model.FriendRequest;
import com.group12.socialmedia.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import com.group12.socialmedia.model.User;

import java.util.Optional;
import java.util.List;

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

    Optional<FriendRequest> findBySenderAndReceiver(User sender, User receiver);

    List<FriendRequest> findByReceiverAndStatus(User receiver, RequestStatus status);

    List<FriendRequest> findBySenderOrReceiver(User sender, User receiver);
}