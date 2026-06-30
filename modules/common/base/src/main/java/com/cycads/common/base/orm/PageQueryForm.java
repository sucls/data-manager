package com.cycads.common.base.orm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageQueryForm {
    private Pager pager;
    private List<Condition> conditions = new ArrayList<>(10);
    private List<Order> orders = new ArrayList<>(1);

    public void customOperation(String prop, Condition.Operator operator) {
        if (conditions == null) {
            return;
        }
        for (Condition condition : conditions) {
            if (condition.getProperty().equals(prop)) {
                condition.resetCondition(prop, operator.name(), condition.getValue());
            }
        }
    }
}
