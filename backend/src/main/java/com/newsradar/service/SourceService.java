package com.newsradar.service;

import com.newsradar.dto.SourceRequest;
import com.newsradar.exception.BusinessException;
import com.newsradar.model.Source;
import com.newsradar.repository.SourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 管理端：资讯源的增、改、查（删除只做停用 enabled=0，避免影响历史资讯） */
@Service
public class SourceService {

    private final SourceRepository sourceRepository;

    public SourceService(SourceRepository sourceRepository) {
        this.sourceRepository = sourceRepository;
    }

    public List<Source> list() {
        return sourceRepository.findAll();
    }

    @Transactional
    public Source create(SourceRequest req) {
        Source s = new Source();
        apply(s, req);
        return sourceRepository.save(s);
    }

    @Transactional
    public Source update(Long id, SourceRequest req) {
        Source s = sourceRepository.findById(id).orElseThrow(() -> new BusinessException(404, "资讯源不存在"));
        apply(s, req);
        return sourceRepository.save(s);
    }

    private void apply(Source s, SourceRequest req) {
        s.setName(req.getName().trim());
        s.setKind(req.getKind().trim());
        s.setUrl(req.getUrl().trim());
        s.setUseProxy(Boolean.TRUE.equals(req.getUseProxy()));
        s.setEnabled(req.getEnabled() == null || req.getEnabled());
    }
}
