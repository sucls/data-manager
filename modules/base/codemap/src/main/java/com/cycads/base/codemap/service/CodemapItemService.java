package com.cycads.base.codemap.service;

import com.cycads.base.codemap.dto.CodemapItemTreeNode;
import com.cycads.base.codemap.entity.CodemapItem;
import com.cycads.common.base.service.BaseService;

import java.util.List;

/**
 * 码表项服务
 */
public interface CodemapItemService extends BaseService<CodemapItem, Long> {
    /**
     *
     * @param codemapCode
     * @return
     */
    List<CodemapItemTreeNode> findCodemapItemTree(String codemapCode);
}
