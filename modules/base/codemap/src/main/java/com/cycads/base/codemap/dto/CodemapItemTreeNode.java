package com.cycads.base.codemap.dto;

import com.cycads.common.core.dataobj.tree.ITreeNode;

/**
 * 码表项树节点
 */
public interface CodemapItemTreeNode extends ITreeNode {

    String getCode();

    Integer getInputting();

    String getDescription();

}
