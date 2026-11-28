package com.agriloop.service;

import com.agriloop.model.Notification;
import com.agriloop.model.User;
import com.agriloop.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    public void send(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        repo.save(n);
    }

    @Transactional(readOnly = true)
    public List<Notification> latest(Long userId) {
        return repo.findTop50ByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markAllSeen(Long userId) {
        List<Notification> unseen = repo.findByUserIdAndSeenFalse(userId);
        unseen.forEach(n -> n.setSeen(true));
        repo.saveAll(unseen);
    }
}
