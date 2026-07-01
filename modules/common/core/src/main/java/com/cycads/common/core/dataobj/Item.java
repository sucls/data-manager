package com.cycads.common.core.dataobj;


import lombok.Data;

import java.io.Serializable;

/**
 * @author sucl
 * @date 2026/7/1 20:27
 * @since 1.0.0
 */
@Data
public class Item implements Serializable {

    private String id;

    private String text;

}
