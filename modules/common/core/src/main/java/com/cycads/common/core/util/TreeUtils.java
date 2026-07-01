package com.cycads.common.core.util;

import com.cycads.common.core.dataobj.tree.ITreeNode;

import java.util.*;

/**
 * 树结构工具类
 * <p>
 * 提供将扁平节点列表构建为树结构、树遍历、查找等常用操作。
 * 节点需实现 {@link ITreeNode} 接口，通过 pid-id 关系建立父子关联。
 * </p>
 *
 * @author sucl
 * @since 1.0.0
 */
public class TreeUtils {

    /**
     * 将扁平节点列表构建为树结构
     * <p>
     * 根据 pid-id 关系将节点组织为树。
     * 根节点（pid 为 null 或 pid 不存在于节点列表中）作为顶层节点返回。
     * </p>
     *
     * @param nodes 扁平节点列表（可以是数据库查询结果、DTO 列表等）
     * @param <T>   节点类型，需实现 {@link ITreeNode}
     * @return 树结构的根节点列表（每个根节点通过 {@link ITreeNode#getChildren()} 包含子节点）
     */
    public static <T extends ITreeNode> List<T> buildTree(List<T> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 按 id 建立索引
        Map<String, T> nodeMap = new LinkedHashMap<>((int) (nodes.size() / 0.75f) + 1);
        for (T node : nodes) {
            nodeMap.put(node.getId(), node);
        }

        // 2. 建立父子关系，同时标记有父节点的节点（非根节点）
        Set<String> nonRootIds = new HashSet<>((int) (nodes.size() / 0.75f) + 1);
        for (T node : nodes) {
            String pid = node.getPid();
            if (pid != null && nodeMap.containsKey(pid)) {
                nodeMap.put(pid, addChild(nodeMap.get(pid), node));
                nonRootIds.add(node.getId());
            }
        }

        // 3. 收集根节点（不在 nonRootIds 中的节点）
        List<T> rootNodes = new ArrayList<>();
        for (Map.Entry<String, T> entry : nodeMap.entrySet()) {
            if (!nonRootIds.contains(entry.getKey())) {
                rootNodes.add(entry.getValue());
            }
        }

        // 4. 按 sort 排序
        sortTree(rootNodes);
        return rootNodes;
    }

    /**
     * 从根节点列表中查找指定 id 的节点（深度优先）
     *
     * @param rootNodes 根节点列表
     * @param id        目标节点 id
     * @param <T>       节点类型
     * @return 匹配的节点，未找到返回 null
     */
    @SuppressWarnings("unchecked")
    public static <T extends ITreeNode> T findNode(List<T> rootNodes, String id) {
        if (rootNodes == null || id == null) {
            return null;
        }
        for (T node : rootNodes) {
            if (id.equals(node.getId())) {
                return node;
            }
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                T found = findNode((List<T>) node.getChildren(), id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * 扁平化树结构（深度优先遍历）
     *
     * @param rootNodes 根节点列表
     * @param <T>       节点类型
     * @return 所有节点的扁平列表（按深度优先顺序）
     */
    @SuppressWarnings("unchecked")
    public static <T extends ITreeNode> List<T> flatten(List<T> rootNodes) {
        if (rootNodes == null || rootNodes.isEmpty()) {
            return Collections.emptyList();
        }
        List<T> result = new ArrayList<>();
        for (T node : rootNodes) {
            result.add(node);
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                result.addAll(flatten((List<T>) node.getChildren()));
            }
        }
        return result;
    }

    /**
     * 获取从根到指定节点的路径
     *
     * @param rootNodes 根节点列表
     * @param id        目标节点 id
     * @param <T>       节点类型
     * @return 从根到目标节点的路径列表（包含根和目标），未找到返回空列表
     */
    public static <T extends ITreeNode> List<T> getPath(List<T> rootNodes, String id) {
        if (rootNodes == null || id == null) {
            return Collections.emptyList();
        }
        List<T> path = new ArrayList<>();
        if (findPath(rootNodes, id, path)) {
            return path;
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    private static <T extends ITreeNode> boolean findPath(List<T> nodes, String id, List<T> path) {
        for (T node : nodes) {
            path.add(node);
            if (id.equals(node.getId())) {
                return true;
            }
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                if (findPath((List<T>) node.getChildren(), id, path)) {
                    return true;
                }
            }
            path.remove(path.size() - 1);
        }
        return false;
    }

    /**
     * 按 {@link ITreeNode#getSort()} 对树节点排序
     *
     * @param nodes 节点列表
     */
    @SuppressWarnings("unchecked")
    public static <T extends ITreeNode> void sortTree(List<T> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        nodes.sort(Comparator.nullsLast(
                Comparator.comparing(T::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
        ));
        for (T node : nodes) {
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                sortTree((List<T>) node.getChildren());
            }
        }
    }

    /**
     * 向父节点添加子节点
     * <p>
     * 若父节点的 children 为 null（如 JPA 投影），则通过 {@link TreeNodeWrapper} 包装，
     * 为其提供可变的 children 列表。
     * </p>
     *
     * @param parent 父节点
     * @param child  子节点
     * @param <T>    节点类型
     * @return 父节点（可能被包装），调用方应将此引用更新至 nodeMap
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends ITreeNode> T addChild(T parent, T child) {
        List children = parent.getChildren();
        if (children != null) {
            children.add(child);
            return parent;
        }
        // children 为 null，创建包装器
        TreeNodeWrapper wrapper = new TreeNodeWrapper(parent);
        wrapper.children.add(child);
        return (T) wrapper;
    }

    /**
     * 树节点包装器
     * <p>
     * 用于包装 {@link ITreeNode} 实现，提供可变的 children 列表。
     * 当原始节点的 {@link #getChildren()} 返回 null 时（如 JPA 投影），
     * 使用包装器为其提供可变的 children 支持。
     * </p>
     */
    public static class TreeNodeWrapper implements ITreeNode {
        private final ITreeNode delegate;
        private List<ITreeNode> children;

        TreeNodeWrapper(ITreeNode delegate) {
            this.delegate = delegate;
            this.children = new ArrayList<>();
        }

        static <T extends ITreeNode> T wrap(T node) {
            if (node instanceof TreeNodeWrapper) {
                return node;
            }
            return (T) new TreeNodeWrapper(node);
        }

        @Override
        public String getId() { return delegate.getId(); }

        @Override
        public String getText() { return delegate.getText(); }

        @Override
        public String getPid() { return delegate.getPid(); }

        @Override
        public Double getSort() { return delegate.getSort(); }

        @Override
        public List<? extends ITreeNode> getChildren() { return children; }

        @Override
        public Object getData() { return delegate.getData(); }
    }

}
