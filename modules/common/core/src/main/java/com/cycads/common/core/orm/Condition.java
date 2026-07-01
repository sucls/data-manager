package com.cycads.common.core.orm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Singular;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 条件
 */
@Data
@AllArgsConstructor
public class Condition {
    private LogicalOperators logicalOperator = LogicalOperators.And;

    private String property;
    private String operator = Operator.EQUALS.name();
    private Object value;
    /**
     * 用于IN和NOT_IN和BETWEEN
     */
    @Singular("addValue")
    private List<Object> values;
    /**
     * 条件分组，用于有or条件时
     */
    @Singular("addCondition")
    private List<Condition> conditions;

    public Condition() {

    }

    public LogicalOperators getLogicalOperator() {
        return logicalOperator == null ? LogicalOperators.And : logicalOperator;
    }

    public String getOperator() {
        return StringUtils.hasLength(operator) ? operator : Operator.EQUALS.name();
    }

    public void resetCondition(String property, String operator, Object value) {
        this.property = property;
        this.operator = operator;
        this.value = value;
    }

    public Condition(String property, Object value) {
        this(property, Operator.EQUALS.name(), value);
    }

    public Condition(String property, String operator, Object value) {
        this.property = property;
        this.operator = StringUtils.hasLength(operator) ? operator : Operator.EQUALS.name();
        this.value = value;
        this.logicalOperator = LogicalOperators.And;
    }

    public enum Operator {
        NOT_EQUALS,
        EQUALS,
        LIKE,
        START_WITHS,
        END_WITHS,
        IN,
        NOT_IN,
        LEFT,
        LEFT_EQ,
        RIGHT,
        RIGHT_EQ,
        IS_NULL,
        NOT_NULL;

        private static Map<String, Operator> operatorMap;

        static {
            operatorMap = Arrays.stream(Operator.values()).collect(Collectors.toMap(v -> v.name(), v -> v, (a, b) -> a));
        }

        /**
         *
         * @param name
         * @return
         */
        public static Operator of(String name) {
            if (name == null) {
                return EQUALS;
            }
            return operatorMap.get(name);
        }
    }

    /**
     * 条件构建器
     */
    public static class ConditionBuilder {

        private List<Condition> conditions;

        private ConditionBuilder() {
            this.conditions = new ArrayList<>();
        }

        public static ConditionBuilder create() {
            return new ConditionBuilder();
        }

        public ConditionBuilder and(String prop,Object value) {
            return and(prop, Operator.EQUALS, value);
        }

        public ConditionBuilder and(String prop, Condition.Operator operator, Object value) {
            //
            if (value == null
                    || (value instanceof String && !StringUtils.hasLength(value.toString())) ) {
                return this;
            }
            conditions.add(new Condition(prop, operator.name(), value));
            return this;
        }

        public List<Condition> build() {
            return this.conditions;
        }

    }

}
