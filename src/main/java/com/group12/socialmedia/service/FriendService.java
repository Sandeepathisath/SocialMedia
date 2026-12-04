package com.group12.socialmedia.service;

import com.group12.socialmedia.model.FriendRequest;
import com.group12.socialmedia.model.RequestStatus;
import com.group12.socialmedia.model.User;
import com.group12.socialmedia.repository.FriendRequestRepository;
import com.group12.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FriendService {

    @Autowired
    private FriendRequestRepository repo;

    @Autowired
    private UserRepository userRepo;

    // -------------------------
    // SEND REQUEST
    // -------------------------
    public void sendRequest(User sender, User receiver) {

        if (sender.getId().equals(receiver.getId())) return;

        Optional<FriendRequest> existing =
                repo.findBySenderAndReceiver(sender, receiver);

        if (existing.isPresent()) return;

        FriendRequest request = new FriendRequest();
        request.setSender(sender);
        request.setReceiver(receiver);
        request.setStatus(RequestStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());

        repo.save(request);
    }

    // -------------------------
    // GET PENDING REQUESTS (IMPORTANT)
    // -------------------------
    public List<FriendRequest> getPendingRequests(User user) {
        return repo.findByReceiverAndStatus(user, RequestStatus.PENDING);
    }

    // -------------------------
    // ACCEPT REQUEST
    // -------------------------
    public void acceptRequest(Long id) {

        FriendRequest req = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        req.setStatus(RequestStatus.ACCEPTED);
        repo.save(req);

        // Update friendCount for both users
        User sender = req.getSender();
        User receiver = req.getReceiver();

        sender.setFriendCount(sender.getFriendCount() + 1);
        receiver.setFriendCount(receiver.getFriendCount() + 1);

        userRepo.save(sender);
        userRepo.save(receiver);
    }

    // -------------------------
    // DECLINE REQUEST
    // -------------------------
    public void declineRequest(Long id) {

        FriendRequest req = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        req.setStatus(RequestStatus.DECLINED);
        repo.save(req);
    }
}