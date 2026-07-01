package com.cycads.common.base.repository;

import com.cycads.common.core.orm.Condition;
import com.cycads.common.core.orm.Order;
import com.cycads.common.core.orm.Pager;
import com.cycads.common.core.orm.PagerRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * IRepository
 */
@NoRepositoryBean
public interface IRepository<T, PK extends Serializable> extends JpaRepository<T, PK> {

    List<T> commonQuery(Collection<Condition> conditions, Collection<Order> orders);

    PagerRecords findByPager(Pager pager, Collection<Condition> collections, Collection<Order> orders);

    PagerRecords complexFindByPager(Pager pager, Collection<Condition> collections, Collection<Order> orders);

}
