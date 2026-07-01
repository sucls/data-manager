package com.cycads.common.core.dataobj.tree;

import java.util.List;

/**
 * ITree节点
 */
public interface ITreeNode {

    String getId();

    String getText();

    String getPid();

    Double getSort();

    List<? extends ITreeNode> getChildren();

    Object getData();

}
