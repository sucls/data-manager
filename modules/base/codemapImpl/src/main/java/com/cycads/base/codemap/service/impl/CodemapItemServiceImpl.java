package com.cycads.base.codemap.service.impl;

import com.cycads.base.codemap.dto.CodemapItemTreeNode;
import com.cycads.base.codemap.entity.CodemapItem;
import com.cycads.base.codemap.repository.CodemapItemRepository;
import com.cycads.base.codemap.service.CodemapItemService;
import com.cycads.common.base.service.BaseServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 码表项服务实现
 */
@Service
public class CodemapItemServiceImpl extends BaseServiceImpl<CodemapItem, Long> implements CodemapItemService {

    private CodemapItemRepository codemapItemRepository;

    public CodemapItemServiceImpl(CodemapItemRepository codemapItemRepository) {
        super(codemapItemRepository);
        this.codemapItemRepository = codemapItemRepository;
    }

    /**
     *
     * @param codemapCode
     * @return
     */
    @Override
    public List<CodemapItemTreeNode> findCodemapItemTree(String codemapCode) {
        return codemapItemRepository.findCodemapItemTree(codemapCode);
    }
}
