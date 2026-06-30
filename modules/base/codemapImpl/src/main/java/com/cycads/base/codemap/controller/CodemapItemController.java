package com.cycads.base.codemap.controller;

import com.cycads.base.codemap.dto.CodemapItemTreeNode;
import com.cycads.base.codemap.entity.CodemapItem;
import com.cycads.base.codemap.service.CodemapItemService;
import com.cycads.common.base.controller.BaseController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 码表项控制器
 */
@RestController
@RequestMapping("/codemapItem")
public class CodemapItemController extends BaseController<CodemapItem, Long> {

    private CodemapItemService codemapItemService;

    public CodemapItemController(CodemapItemService baseService) {
        super(baseService);
        codemapItemService = baseService;
    }

    /**
     *
     * @param codemapCode
     * @return
     */
    @PostMapping("/findCodemapItemTree")
    public List<CodemapItemTreeNode> findCodemapItemTree(@RequestParam("codemapCode") String codemapCode) {
        return codemapItemService.findCodemapItemTree(codemapCode);
    }
}
