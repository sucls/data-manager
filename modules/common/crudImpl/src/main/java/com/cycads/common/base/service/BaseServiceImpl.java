package com.cycads.common.base.service;

import com.cycads.common.base.repository.IRepository;
import com.cycads.common.core.orm.Condition;
import com.cycads.common.core.orm.Order;
import com.cycads.common.core.orm.Pager;
import com.cycads.common.core.orm.PagerRecords;
import com.cycads.common.domain.BaseDomain;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 基础服务实现
 */
public abstract class BaseServiceImpl<T, PK extends Serializable> implements BaseService<T, PK> {

    protected final IRepository<T, PK> repository;

    public BaseServiceImpl(IRepository<T, PK> repository) {
        this.repository = repository;
    }

    @Override
    public T findById(PK id) {
        return repository.findById(id).orElseGet(() -> null);
    }

    @Override
    public List<T> findByIds(Collection<PK> ids) {
        return repository.findAllById(ids);
    }

    @Override
    public List<T> findAll(Collection<Condition> collections, Collection<Order> orders) {
        return repository.commonQuery(collections, orders);
    }

    @Override
    public List<T> findAll(T entity) {
        ExampleMatcher matcher = ExampleMatcher.matching();
        Example<T> example = Example.of(entity, matcher);
        return repository.findAll(example);
    }

    @Override
    public T findOne(T entity) {
        ExampleMatcher matcher = ExampleMatcher.matching();
        List<T> all = repository.findAll(Example.of(entity, matcher));
        return all.size() > 0 ? all.get(0) : null;
    }

    @Override
    public PagerRecords<T> findByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders) {
        return repository.findByPager(pager, conditions, orders);
    }

    @Override
    public PagerRecords<T> complexFindByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders) {
        return repository.complexFindByPager(pager, conditions, orders);
    }

    /**
     * 主键策略： GenerationType.IDENTITY， id有数据则更新，否则新增（id自增）
     *
     * @param entity
     * @return
     */
    @Transactional
    @Override
    public T save(T entity) {
        return repository.save(entity);
    }

    @Transactional
    @Override
    public T update(T entity) {
        return repository.save(entity);
    }

    @Transactional
    @Override
    public T saveAndFlush(T entity) {
        return repository.saveAndFlush(entity);
    }

    /**
     *
     * @param entities
     * @return
     */
    @Transactional
    @Override
    public List<T> saveAll(List<T> entities) {
        return repository.saveAll(entities);
    }

    @Override
    public int deleteById(PK id) {
        repository.deleteById(id);
        return 1;
    }

    @Override
    public int delete(T entity) {
        repository.delete(entity);
        return 1;
    }

    @Override
    public int deleteByIds(Collection<PK> ids) {
        repository.deleteAllById(ids);
        return ids.size();
    }

    @Override
    public int removeById(PK id) {
        T entity = findById(id);
        if (entity != null && entity instanceof BaseDomain domain) {
            domain.setDeleted(1);
            return update(entity) == null ? 0 : 1;
        }
        return 0;
    }

    @Override
    public int remove(T entity) {
        List<T> all = findAll(entity);
        if (all != null && all.size() > 0) {
            List<T> toDelete = new ArrayList<>();
            for (T t : all) {
                if (t instanceof BaseDomain domain) {
                    domain.setDeleted(1);
                    toDelete.add(t);
                }
            }
            return saveAll(toDelete) == null ? 0 : toDelete.size();
        }
        return 0;
    }

    @Override
    public int removeByIds(Collection<PK> ids) {
        List<T> all = findByIds(ids);
        if (all != null && all.size() > 0) {
            List<T> toDelete = new ArrayList<>();
            for (T t : all) {
                if (t instanceof BaseDomain domain) {
                    domain.setDeleted(1);
                    toDelete.add(t);
                }
            }
            return saveAll(toDelete) == null ? 0 : toDelete.size();
        }
        return 0;
    }
}
