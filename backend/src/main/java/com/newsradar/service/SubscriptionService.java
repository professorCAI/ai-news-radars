package com.newsradar.service;

import com.newsradar.exception.BusinessException;
import com.newsradar.model.Subscription;
import com.newsradar.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 订阅关键词：增、删、查（同一用户同一关键词只能一条） */
@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    public List<Subscription> list(Long userId) {
        return subscriptionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Subscription add(Long userId, String keyword) {
        String k = keyword == null ? "" : keyword.trim();
        if (k.isEmpty()) {
            throw new BusinessException(400, "关键词不能为空");
        }
        if (subscriptionRepository.findByUserIdAndKeyword(userId, k).isPresent()) {
            throw new BusinessException(409, "已经订阅过这个关键词");
        }
        Subscription s = new Subscription();
        s.setUserId(userId);
        s.setKeyword(k);
        return subscriptionRepository.save(s);
    }

    @Transactional
    public void remove(Long userId, Long id) {
        Subscription s = subscriptionRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "订阅不存在"));
        if (!s.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己的订阅");
        }
        subscriptionRepository.delete(s);
    }
}
