package com.cycads.common.base.repository;

import com.cycads.common.core.orm.Condition;
import com.cycads.common.core.orm.Order;
import com.cycads.common.core.orm.Pager;
import com.cycads.common.core.orm.PagerRecords;
import com.cycads.common.orm.DaoHelper;
import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

@NoRepositoryBean
public class BaseRepository<T, PK extends Serializable> extends SimpleJpaRepository<T, PK> implements IRepository<T, PK> {

    private final EntityManager jpaEntityManager;

    private final JpaEntityInformation<T, PK> jpaEntityInformation;


    public BaseRepository(JpaEntityInformation<T, PK> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
        this.jpaEntityInformation = entityInformation;
        this.jpaEntityManager = entityManager;
    }

    /**
     * 通用条件查询
     *
     * @param conditions 查询条件
     * @param orders     排序条件
     * @return 实体列表
     */
    public List<T> commonQuery(Collection<Condition> conditions, Collection<Order> orders) {
        return findAll(withSoftDeleteFilter(DaoHelper.conditionsToSpecification(conditions)),
                DaoHelper.convert2Sort(orders));
    }

    /**
     * 基于 Example 的分页查询
     * <p>
     * 功能有限（不支持 OR、范围查询、NOT_EQUALS 的 null 处理），
     * 建议使用 {@link #complexFindByPager(Pager, Collection, Collection)} 替代。
     * </p>
     *
     * @deprecated 使用 {@link #complexFindByPager(Pager, Collection, Collection)} 替代
     */
    @Deprecated
    public PagerRecords findByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders) {
        return complexFindByPager(pager, conditions, orders);
    }

    /**
     * 基于 Specification 的分页查询（支持复杂条件）
     *
     * @param pager      分页参数
     * @param conditions 查询条件
     * @param orders     排序条件
     * @return 分页记录
     */
    public PagerRecords<T> complexFindByPager(Pager pager, Collection<Condition> conditions, Collection<Order> orders) {
        Pageable pageable = DaoHelper.convert2Pageable(pager, orders);
        Page<T> page = findAll(withSoftDeleteFilter(DaoHelper.conditionsToSpecification(conditions)), pageable);
        return new PagerRecords<>(page.getContent(), page.getTotalElements());
    }

    /**
     * 为继承 {@link BaseDomain} 的实体自动追加软删除过滤（deleted = 0）
     */
    private Specification<T> withSoftDeleteFilter(Specification<T> spec) {
        if (!BaseDomain.class.isAssignableFrom(jpaEntityInformation.getJavaType())) {
            return spec;
        }
        return (root, query, criteriaBuilder) -> {
            Predicate deletedFalse = criteriaBuilder.equal(root.get("deleted"), 0);
            Predicate restriction = spec.toPredicate(root, query, criteriaBuilder);
            if (restriction != null) {
                return criteriaBuilder.and(restriction, deletedFalse);
            }
            return deletedFalse;
        };
    }

}
