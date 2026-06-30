package com.cycads.common.base.orm;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * ID集合
 */
@Getter
@Setter
public class Ids<T> {

    private List<T> ids;

}
