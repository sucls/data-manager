package com.cycads.common.base.orm;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 数据访问助手
 */
public class DaoHelper {
    public static <T> Example<T> conditions2Example(Class<T> modelClazz, Collection<Condition> conditions) {
        T entity = (T) BeanUtils.instantiateClass(modelClazz);
        ExampleMatcher matcher = ExampleMatcher.matching();
        if (conditions != null)
            for (Condition condition : conditions) {
                if (condition.getValue() != null) {
                    setPropertyValue(entity, condition.getProperty(), condition.getValue());
                    if ("LIKE".equals(condition.getOperator())) {
                        matcher = matcher.withMatcher(condition.getProperty(), ExampleMatcher.GenericPropertyMatchers.contains());
                        continue;
                    }
                    if ("START".equals(condition.getOperator())) {
                        matcher = matcher.withMatcher(condition.getProperty(), ExampleMatcher.GenericPropertyMatchers.startsWith());
                        continue;
                    }
                    if ("IN".equals(condition.getOperator()))
                        matcher = matcher.withMatcher(condition.getProperty(), ExampleMatcher.GenericPropertyMatchers.contains());
                }
            }
        return Example.of(entity, matcher);
    }

    public static Sort convert2Sort(Collection<Order> orderList) {
        List<Sort.Order> sortOrders = new ArrayList<>();
        if (orderList != null)
            for (Order order : orderList) {
                if (order.isAscending()) {
                    sortOrders.add(Sort.Order.asc(order.getProperty()));
                    continue;
                }
                sortOrders.add(Sort.Order.desc(order.getProperty()));
            }
        if (sortOrders.isEmpty())
            return Sort.unsorted();
        return Sort.by(sortOrders);
    }

    public static <T> Example<T> buildExampleByProperty(Class<T> modelClazz, String property, Object value) {
        T entity = (T) BeanUtils.instantiateClass(modelClazz);
        setPropertyValue(entity, property, value);
        return Example.of(entity);
    }

    public static Pageable convert2Pageable(Pager pager, Collection<Order> orders) {
        int pageIndex = pager.getPageIndex() - 1;
        if (pageIndex < 0)
            pageIndex = 0;
        return PageRequest.of(pageIndex, pager.getPageSize(), convert2Sort(orders));
    }

    public static <T> Predicate buildPredicate(Root<T> root, Condition condition, CriteriaBuilder criteriaBuilder) {
        Predicate predicate = null;
        if (condition.getValue() != null) {
            String operator = condition.getOperator();
            if (operator == null) {
                operator = "EQUALS";
            }

            if ("EQUALS".equals(operator)) {
                predicate = criteriaBuilder.equal(root.get(condition.getProperty()), condition.getValue());
            }
            if ("NOT_EQUALS".equals(operator)) {
                predicate = criteriaBuilder.notEqual(root.get(condition.getProperty()), condition.getValue().toString());
            } else if ("LIKE".equals(operator)) {
                predicate = criteriaBuilder.like(root.get(condition.getProperty()), "%" + condition.getValue().toString() + "%", '\\');
            } else if ("START_WITHS".equals(operator)) {
                predicate = criteriaBuilder.like(root.get(condition.getProperty()), "%" + condition.getValue().toString(), '\\');
            } else if ("END_WITHS".equals(operator)) {
                predicate = criteriaBuilder.like(root.get(condition.getProperty()), condition.getValue().toString() + "%", '\\');
            } else if ("IN".equals(operator)) {
                if (condition.getValue() instanceof Object[] asArray) {
                    predicate = root.get(condition.getProperty()).in(asArray);
                } else if (condition.getValue() instanceof List asList) {
                    predicate = root.get(condition.getProperty()).in(asList.toArray(new Object[0]));
                }
//                CriteriaBuilder.In in = criteriaBuilder.in(root.get(condition.getProperty()),condition.getValue());
            } else if ("LEFT".equals(operator)) {
                predicate = criteriaBuilder.lessThan(root.get(condition.getProperty()), condition.getValue().toString());
            } else if ("LEFT_EQ".equals(operator)) {
                predicate = criteriaBuilder.lessThanOrEqualTo(root.get(condition.getProperty()), condition.getValue().toString());
            } else if ("RIGHT".equals(operator)) {
                predicate = criteriaBuilder.greaterThan(root.get(condition.getProperty()), condition.getValue().toString());
            } else if ("RIGHT_EQ".equals(operator)) {
                predicate = criteriaBuilder.greaterThanOrEqualTo(root.get(condition.getProperty()), condition.getValue().toString());
            } else if ("IS_NULL".equals(operator)) {
                predicate = criteriaBuilder.isNull(root.get(condition.getProperty()));
            } else if ("NOT_NULL".equals(operator)) {
                predicate = criteriaBuilder.isNotNull(root.get(condition.getProperty()));
            }
        }
        return predicate;
    }


    public static <T> Specification<T> conditionsToSpecification(Collection<Condition> conditions) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (!CollectionUtils.isEmpty(conditions)) {
                List<Predicate> predicates = new ArrayList<>();
                conditions.forEach(condition -> {
                    Predicate predicate = DaoHelper.buildPredicate(root, condition, criteriaBuilder);
                    if (predicate != null) {
                        predicates.add(predicate);
                    }
                });
                if (predicates.size() > 0) {
                    criteriaQuery.where(criteriaBuilder.and(predicates.toArray(new Predicate[0])));
                }
            }
            return criteriaQuery.getRestriction();
        };
    }

    private static void setPropertyValue(Object entity, String property, Object value) {
        BeanWrapper wrapper = new BeanWrapperImpl(entity);
        wrapper.setPropertyValue(property, value);
    }

}
