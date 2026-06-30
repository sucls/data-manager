package com.cycads.base.codemap.service.impl;

import com.cycads.base.codemap.entity.Codemap;
import com.cycads.base.codemap.entity.CodemapItem;
import com.cycads.base.codemap.repository.CodemapItemRepository;
import com.cycads.base.codemap.repository.CodemapRepository;
import com.cycads.base.codemap.service.CodemapService;
import com.cycads.common.base.service.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 码表服务实现
 */
@Service
public class CodemapServiceImpl extends BaseServiceImpl<Codemap, Long> implements CodemapService {

    private CodemapRepository codemapRepository;

    @Resource
    private CodemapItemRepository codecemapItemRepository;
    ;

    public CodemapServiceImpl(CodemapRepository codemapRepository) {
        super(codemapRepository);
        this.codemapRepository = codemapRepository;
    }

    @Override
    public List<CodemapItem> findCodemapItems() {
        List<Codemap> codemaps = codemapRepository.findAll();
        if (CollectionUtils.isEmpty(codemaps)) {
            return Collections.emptyList();
        }
        Map<String, Codemap> codemapMap = new HashMap<>();
        for (Codemap codemap : codemaps) {
            codemapMap.put(codemap.getCode(), codemap);
        }

        List<CodemapItem> codemapItems = codecemapItemRepository.findAll();
        List<CodemapItem> outCodemapItems = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(codemapItems)) {
            for (CodemapItem codemapItem : codemapItems) {
                Codemap codemap = codemapMap.get(codemapItem.getCodemapCode());
                if (codemap == null) {
                    continue;
                }
                codemapItem.setCodemapCode(codemap.getCode());
                codemapItem.setCodemapCaption(codemap.getCaption());
                codemapItem.setCodemapType(codemap.getType());
                outCodemapItems.add(codemapItem);
            }
        } else {
            codemaps.forEach(codemap -> {
                CodemapItem codemapItem = new CodemapItem();
                codemapItem.setCodemapCode(codemap.getCode());
                codemapItem.setCodemapCaption(codemap.getCaption());
                codemapItem.setCodemapType(codemap.getType());
                outCodemapItems.add(codemapItem);
            });
        }
        return outCodemapItems;
    }

    @Override
    public void saveCodemapItems(List<CodemapItem> codemapItems) {
        List<Long> oldIds = new ArrayList<Long>();
        Set<Codemap> codemaps = new HashSet<>();
        for (CodemapItem item : codemapItems) {
            oldIds.add(item.getId());
            codemaps.add(new Codemap(item.getCodemapCode(), item.getCodemapCaption()));
        }

        codemapRepository.saveAll(codemaps);

        List<CodemapItem> savedCodemapItems = codecemapItemRepository.saveAll(codemapItems);
        Map<Long, Long> idMap = new HashMap<>();
        for (int i = 0; i < savedCodemapItems.size(); i++) {
            idMap.put(oldIds.get(i), savedCodemapItems.get(i).getId());
        }

        List<CodemapItem> toUpdate = savedCodemapItems.stream().map(item -> {
            if (item.getPid() != null && idMap.get(item.getPid()) != null && !idMap.get(item.getPid()).equals(item.getPid())) {
                item.setPid(idMap.get(item.getPid()));
                return item;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(toUpdate)) {
            codecemapItemRepository.saveAll(toUpdate);
        }
    }
}
