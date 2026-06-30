package com.cycads.common.base.controller;

import com.cycads.common.base.orm.*;
import com.cycads.common.base.service.BaseService;
import com.cycads.common.domain.BaseDomain;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 基础控制器
 */
public abstract class BaseController<T, PK extends Serializable> {

    protected BaseService<T, PK> baseService;

    public BaseController(BaseService baseService) {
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
        T res = findById(id);
        if (res != null && res instanceof BaseDomain) {
            ((BaseDomain) res).setUpdateTime(LocalDateTime.now());
            ((BaseDomain) res).setDeleted(1);
            baseService.save(res);
            return 1;
        } else {
            throw new UnsupportedOperationException("Not implemented");
        }
    }

    @PostMapping("/logicDeleteByIds")
    public int logicDeleteByIds(@RequestBody Ids<PK> ids) {
        if (CollectionUtils.isEmpty(ids.getIds())) {
            return 0;
        }

        List<T> resList = baseService.findByIds(ids.getIds());

        if (CollectionUtils.isEmpty(resList)) {
            return 0;
        }

        if (resList.get(0) instanceof BaseDomain) {
            for (T res : resList) {
                ((BaseDomain) res).setUpdateTime(LocalDateTime.now());
                ((BaseDomain) res).setDeleted(1);
            }
            baseService.saveAll(resList);
            return resList.size();
        } else {
            throw new UnsupportedOperationException("Not implemented");
        }
    }


}
