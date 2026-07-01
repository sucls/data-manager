package com.cycads.common.base.controller;

import com.cycads.common.base.service.BaseService;
import com.cycads.common.core.orm.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 基础控制器
 */
public abstract class BaseController<T, PK extends Serializable> {

    protected BaseService<T, PK> baseService;

    public BaseController(BaseService<T, PK> baseService) {
        this.baseService = baseService;
    }

    /**
     *
     * @param id
     * @return
     */
    @PostMapping("/findById")
    public T findById(@RequestParam("id") PK id) {
        return baseService.findById(id);
    }

    /**
     *
     * @param ids
     * @return
     */
    @PostMapping("/findByIds")
    public List<T> findByIds(@RequestBody Ids<PK> ids) {
        if (ids == null || ids.getIds() == null || ids.getIds().size() == 0) {
            return Collections.emptyList();
        }
        return baseService.findByIds(ids.getIds());
    }

    /**
     *
     * @param conditions
     * @param orders
     * @return
     */
    @PostMapping("/findAll")
    public List<T> findAll(@RequestParam(required = false, name = "conditions") Collection<Condition> conditions,
                           @RequestParam(required = false, name = "orders") Collection<Order> orders) {
        return baseService.findAll(conditions, orders);
    }

    /**
     *
     * @param pager
     * @param conditions
     * @param orders
     * @return
     */
//    @PostMapping("/findByPager")
    public PagerRecords findByPager(@RequestParam Pager pager,
                                    @RequestParam(required = false, name = "conditions") Collection<Condition> conditions,
                                    @RequestParam(required = false, name = "orders") Collection<Order> orders) {
        return baseService.findByPager(pager, conditions, orders);
    }

    /**
     * 保存
     *
     * @param entity
     * @return
     */
    @PostMapping("/save")
    public T save(@RequestBody T entity) {
        return baseService.save(entity);
    }

    /**
     *
     * @param id
     */
    @PostMapping("/deleteById")
    public int deleteById(@RequestParam("id") PK id) {
        baseService.deleteById(id);
        return 1;
    }

    /**
     *
     * @param ids
     */
    @PostMapping("/deleteByIds")
    public int deleteById(@RequestBody Ids<PK> ids) {
        baseService.deleteByIds(ids.getIds());
        return ids.getIds().size();
    }

    /**
     *
     * @param entity
     */
    @PostMapping("/delete")
    public void delete(@RequestBody T entity) {
        baseService.delete(entity);
    }

    @PostMapping("/logicDeleteById")
    public int logicDeleteById(@RequestParam("id") PK id) {
        return baseService.removeById(id);
    }

    @PostMapping("/logicDeleteByIds")
    public int logicDeleteByIds(@RequestBody Ids<PK> ids) {
        if (ids == null || ids.getIds() == null || ids.getIds().isEmpty()) {
            return 0;
        }
        return baseService.removeByIds(ids.getIds());
    }


}
