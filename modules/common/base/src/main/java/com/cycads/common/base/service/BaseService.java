package com.cycads.common.base.service;

import com.cycads.common.base.orm.Condition;
import com.cycads.common.base.orm.Order;
import com.cycads.common.base.orm.Pager;
import com.cycads.common.base.orm.PagerRecords;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 基础服务
 */
public interface BaseService<T, PK extends Serializable> {

    T findById(PK id);

    List<T> findByIds(Collection<PK> ids);

    List<T> findAll(Collection<Condition> collection, Collection<Order> orders);

    List<T> findAll(T entity);

    T findOne(T entity);

    PagerRecords<T> findByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders);

    PagerRecords<T> complexFindByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders);

    @Transactional
    T save(T entity);

    @Transactional
    T update(T entity);

    @Transactional
    T saveAndFlush(T entity);

    @Transactional
    List<T> saveAll(List<T> entities);

    int deleteById(PK id);

    int delete(T entity);

    int deleteByIds(Collection<PK> ids);

    int removeById(PK id);

    int remove(T entity);

    int removeByIds(Collection<PK> ids);

}
