package com.newsradar.service;

import com.newsradar.dto.RuleRequest;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.Rule;
import com.newsradar.repository.RuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 规则哨兵：用户配置「关键词 / 来源 / 分类」条件，抓取命中即自动收藏 / 发通知 */
@Service
public class RuleService {

    private final RuleRepository ruleRepository;

    public RuleService(RuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    public List<Rule> list(Long userId) {
        return ruleRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Rule create(Long userId, RuleRequest req) {
        checkCondition(req);
        Rule r = new Rule();
        r.setUserId(userId);
        apply(r, req);
        return ruleRepository.save(r);
    }

    @Transactional
    public Rule update(Long userId, Long id, RuleRequest req) {
        checkCondition(req);
        Rule r = ruleRepository.findById(id).orElseThrow(() -> new BusinessException(404, "规则不存在"));
        if (!r.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能修改自己的规则");
        }
        apply(r, req);
        return ruleRepository.save(r);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Rule r = ruleRepository.findById(id).orElseThrow(() -> new BusinessException(404, "规则不存在"));
        if (!r.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己的规则");
        }
        ruleRepository.delete(r);
    }

    private void checkCondition(RuleRequest req) {
        boolean hasKeyword = req.getKeyword() != null && !req.getKeyword().isBlank();
        boolean hasCategory = req.getCategory() != null && !req.getCategory().isBlank();
        if (!hasKeyword && !hasCategory && req.getSourceId() == null) {
            throw new BusinessException(400, "至少设置一个条件：关键词 / 来源 / 分类");
        }
    }

    private void apply(Rule r, RuleRequest req) {
        r.setName(req.getName().trim());
        r.setKeyword(ArticleService.trimToNull(req.getKeyword()));
        r.setSourceId(req.getSourceId());
        r.setCategory(ArticleService.trimToNull(req.getCategory()));
        r.setAutoFavorite(Boolean.TRUE.equals(req.getAutoFavorite()));
        r.setNotify(req.getNotify() == null || req.getNotify());
        r.setEnabled(req.getEnabled() == null || req.getEnabled());
    }
}
