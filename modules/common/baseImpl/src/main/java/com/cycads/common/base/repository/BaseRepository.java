package com.cycads.common.base.repository;

import com.cycads.common.base.orm.*;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

@NoRepositoryBean
public class BaseRepository<T, PK extends Serializable> extends SimpleJpaRepository<T, PK> implements IRepository<T, PK> {

    private EntityManager jpaEntityManager;

    private JpaEntityInformation<T, PK> jpaEntityInformation;


    public BaseRepository(JpaEntityInformation<T, PK> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.jpaEntityInformation = entityInformation;
        this.jpaEntityManager = entityManager;
    }

    /**
     *
     * @param conditions
     * @param orders
     * @return
     */
    public List<T> commonQuery(Collection<Condition> conditions, Collection<Order> orders) {
        return findAll(DaoHelper.conditionsToSpecification(conditions), DaoHelper.convert2Sort(orders));
    }

    /**
     *
     * @param pager
     * @param conditions
     * @param orders
     * @return
     */
    public PagerRecords findByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders) {
        Page<T> page = findAll(DaoHelper.conditions2Example(this.jpaEntityInformation.getJavaType(), conditions), DaoHelper.convert2Pageable(pager, orders));
        return new PagerRecords(page.getContent(), page.getTotalElements());
    }

    /**
     *
     * @param pager
     * @param conditions
     * @param orders
     * @return
     */
    public PagerRecords complexFindByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders) {
        Pageable pageable = DaoHelper.convert2Pageable(pager, orders);
        Page page = findAll(DaoHelper.conditionsToSpecification(conditions), pageable);
        return new PagerRecords(page.getContent(), page.getTotalElements());
    }

}
