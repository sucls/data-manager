package com.cycads.base.codemap.service;

import com.cycads.base.codemap.entity.Codemap;
import com.cycads.base.codemap.entity.CodemapItem;
import com.cycads.common.base.service.BaseService;

import java.util.List;

/**
 * 码表服务
 */
public interface CodemapService extends BaseService<Codemap, Long> {

    List<CodemapItem> findCodemapItems();

    void saveCodemapItems(List<CodemapItem> codemapItems);
}
