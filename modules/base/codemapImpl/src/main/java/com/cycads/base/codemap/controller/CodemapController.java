package com.cycads.base.codemap.controller;

import com.cycads.base.codemap.entity.Codemap;
import com.cycads.base.codemap.service.CodemapService;
import com.cycads.common.base.controller.BaseController;
import com.cycads.common.base.orm.Condition;
import com.cycads.common.base.orm.Pager;
import com.cycads.common.base.orm.PagerRecords;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 码表控制器
 */
@RestController
@RequestMapping("/codemap")
public class CodemapController extends BaseController<Codemap, Long> {

    private CodemapService codemapService;

    public CodemapController(CodemapService codemapService) {
        super(codemapService);
        this.codemapService = codemapService;
    }

    @PostMapping("/findByPager")
    public PagerRecords findByPager(@RequestParam(defaultValue = "0", required = false, name = "pageIndex") Integer pageIndex,
                                    @RequestParam(defaultValue = "15", required = false, name = "pageSize") Integer pageSize,
                                    @RequestBody Codemap codemap) {
        List<Condition> conditions = Condition.ConditionBuilder.create()
                .and("code", Condition.Operator.LIKE, codemap.getCode())
                .and("caption", Condition.Operator.LIKE, codemap.getCaption())
                .build();
        return super.findByPager(new Pager(pageIndex, pageSize), conditions, new ArrayList<>());
    }

}
