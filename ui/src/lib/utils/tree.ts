import { SvelteMap } from 'svelte/reactivity';

export interface TreeNode {
	id: string | number;
	text: string;
	children?: TreeNode[];
	parent?: TreeNode;
	pid?: string | number;
	level?: number;
	leaf?: boolean;
	expanded?: boolean;
	loaded?: boolean;
	group?: string;
	href?: string;
	icon?: string;
	html?: string;
	datas?: Record<string, unknown>;
	// eslint-disable-next-line @typescript-eslint/no-explicit-any
	[key: string]: any;
}

/**
 * Computes the depth of a tree leaf node relative to `<ul role="tree" />`.
 */
export function computeTreeLeafDepth(node: HTMLLIElement | null): number {
	let depth = 0;
	if (node == null) return depth;

	let parentNode = node.parentElement;
	while (parentNode != null && parentNode.getAttribute('role') !== 'tree') {
		parentNode = parentNode.parentElement;
		if (parentNode && parentNode.tagName === 'LI') depth++;
	}
	return depth;
}

/**
 * Find a tree node by id (deep search).
 */
export function findTreeNode<T extends TreeNode>(children: T[], nodeId: string | number): T | null {
	for (const item of children) {
		if (item.id == nodeId) {
			if (item.level === undefined) {
				item.level = (item.datas?.level as number | undefined) ?? item.level;
			}
			return item;
		} else if (Array.isArray(item.children)) {
			const nextItem = findTreeNode(item.children as T[], nodeId);
			if (nextItem) {
				if (nextItem.level === undefined) {
					nextItem.level = (nextItem.datas?.level as number | undefined) ?? nextItem.level;
				}
				return nextItem;
			}
		}
	}
	return null;
}

/**
 * Find all tree nodes matching a predicate (deep search).
 */
export function findTreeNodes<T extends TreeNode>(
	children: T[],
	matcher: (node: T) => boolean
): T[] {
	let result: T[] = [];
	for (const item of children) {
		if (matcher(item)) {
			result = result.concat([item]);
		}
		if (Array.isArray(item.children)) {
			result = result.concat(findTreeNodes(item.children as T[], matcher));
		}
	}
	return result;
}

/**
 * Find the previous sibling node.
 */
export function findPrevNode<T extends TreeNode>(
	children: T[],
	id: string | number,
	pid?: string | number | null
): T | undefined {
	if (!pid) {
		const index = children.map((node) => node.id).indexOf(id);
		return index > 0 ? children[index - 1] : undefined;
	} else {
		const parent = findTreeNode(children, pid);
		if (parent) {
			return findPrevNode((parent.children as T[]) ?? [], id, null);
		}
	}
	return undefined;
}

/**
 * Find the next sibling node.
 */
export function findNextNode<T extends TreeNode>(
	children: T[],
	id: string | number,
	pid?: string | number | null
): T | undefined {
	if (!pid) {
		const index = children.map((node) => node.id).indexOf(id);
		return index < children.length - 2 ? children[index + 1] : undefined;
	} else {
		const parent = findTreeNode(children, pid);
		if (parent) {
			return findNextNode((parent.children as T[]) ?? [], id, null);
		}
	}
	return undefined;
}

/**
 * Find the parent node of a given child node id.
 */
export function findParentNode<T extends TreeNode>(
	node: T,
	childNodeId: string | number
): T | null {
	if (node.children && node.children.length) {
		if (node.children.filter(({ id }) => id == childNodeId).length) {
			return node;
		}
		for (const child of node.children as T[]) {
			const parent = findParentNode(child, childNodeId);
			if (parent) return parent;
		}
	}
	return null;
}

/**
 * Find the path from root to the target node.
 */
export function findPathNodes<T extends TreeNode>(
	children: T[],
	nodeId: string | number,
	parentPathNodes: T[] = []
): T[] {
	for (const item of children) {
		if (item.id == nodeId) {
			return [...parentPathNodes, item];
		} else if (item.children) {
			const itemAncestors = findPathNodes(item.children as T[], nodeId, [...parentPathNodes, item]);
			if (itemAncestors.length) return itemAncestors;
		}
	}
	return [];
}

/**
 * Remove a single node from the tree (mutates the original tree).
 */
export function removeTreeNode<T extends TreeNode>(
	children: T[],
	nodeId: string | number,
	parentNode?: T | null
): T | null {
	for (let i = 0; i < children.length; i++) {
		const item = children[i];
		if (item.id == nodeId) {
			children.splice(i, 1);
			return parentNode ?? null;
		} else if (Array.isArray(item.children)) {
			const parent = removeTreeNode(item.children as T[], nodeId, item);
			if (parent) return parent;
		}
	}
	return null;
}

/**
 * Remove multiple nodes from the tree (mutates the original tree).
 */
export function removeTreeNodes<T extends TreeNode>(
	children: T[],
	nodeIds: (string | number)[],
	parentNode?: T | null
): T | null {
	for (let i = 0; i < children.length; i++) {
		const item = children[i];
		if (nodeIds && nodeIds.includes(item.id)) {
			children.splice(i, 1);
			return parentNode ?? null;
		} else if (Array.isArray(item.children)) {
			const parent = removeTreeNodes(item.children as T[], nodeIds, item);
			if (parent) return parent;
		}
	}
	return null;
}

/**
 * Flatten a tree into a list.
 * @param onlyLeaf - Only include leaf nodes.
 * @param childrenKey - Key used for child nodes.
 * @param level - Starting level.
 * @param parent - Parent node info to attach.
 */
export function traverse<T extends TreeNode>(
	children: T[] | undefined | null,
	onlyLeaf = false,
	childrenKey: keyof T = 'children',
	level = 1,
	parent?: T
): T[] {
	if (!children) return [];
	let nodes: T[] = [];
	children.forEach((node) => {
		const nodeChildren = node[childrenKey] as T[] | undefined;
		const isLeaf = !nodeChildren || !nodeChildren.length;

		Object.assign(
			node,
			{ level, leaf: isLeaf },
			parent ? { parent: { id: parent.id, text: parent.text } } : {}
		);

		if (!onlyLeaf || (onlyLeaf && isLeaf)) {
			nodes.push(node);
		}

		if (Array.isArray(nodeChildren)) {
			nodes = [...nodes, ...traverse(nodeChildren, onlyLeaf, childrenKey, level + 1, node)];
		}
	});
	return nodes;
}

/**
 * Find the first node matching the given group.
 */
export function findFirstNodeByGroup<T extends TreeNode>(
	children: T[],
	group: string
): T | undefined {
	const flatNodes = traverse(children);
	return flatNodes.find((node) => group === node.group);
}

/**
 * Collect all node ids (deep search).
 */
export function findNodeIds<T extends TreeNode>(
	children: T[] | undefined | null
): (string | number)[] {
	if (!children) return [];
	let ids: (string | number)[] = [];
	children.forEach((node) => {
		ids.push(node.id);
		if (node.children) {
			ids = [...ids, ...findNodeIds(node.children as T[])].filter((id) => !!id);
		}
	});
	return ids;
}

interface PathData {
	href?: string;
	icon?: string;
	group?: string;
	html?: string;
	// eslint-disable-next-line @typescript-eslint/no-explicit-any
	[key: string]: any;
}

/**
 * Build a tree from slash-separated paths.
 */
export function buildPathTree(
	paths: string[],
	prefix = '',
	pathDataMap: Record<string, PathData> = {}
): TreeNode[] {
	void prefix;
	const children: TreeNode[] = [];
	const root: TreeNode = { id: 'root', text: 'root', children };
	const pathNodeMap = new SvelteMap<string, TreeNode>();

	paths.forEach((path, index) => {
		const splits = path.split('/');
		const node: TreeNode = {
			id: `node_${index}`,
			text: splits[splits.length - 1],
			children: [],
			datas: { path }
		};

		const data = pathDataMap[path];
		if (data) {
			node.datas = { ...node.datas, ...data };
			node.href = data.href;
			node.icon = data.icon;
			node.group = data.group;
			if (data.html) {
				node.text = '';
				node.html = data.html;
			}
		}

		let parent = root;
		if (splits.length > 2) {
			const parentPath = splits.slice(0, splits.length - 1).join('/');
			parent = pathNodeMap.get(parentPath) || root;
		}
		if (parent.children) {
			parent.children.push(node);
		}

		pathNodeMap.set(path, node);
	});

	return children;
}

/**
 * Build a tree from indented text lines.
 */
export function buildIndentTree(
	texts: string[],
	dataFunc?: (index: number) => Record<string, unknown>
): TreeNode[] {
	const nodes: TreeNode[] = [];
	let minLevel = 9;
	texts.forEach((text, index) => {
		const level = text.length - text.trimStart().length + 1;
		const node: TreeNode = {
			id: `node_${index}`,
			text: text.trim(),
			level,
			datas: { ...(dataFunc ? dataFunc(index) : {}), index }
		};
		minLevel = Math.min(minLevel, level);
		nodes.push(node);
	});
	if (minLevel !== 1) {
		nodes.forEach((node) => (node.level! -= minLevel - 1));
	}
	return buildLevelTree(nodes);
}

/**
 * Build a tree from nodes with explicit level.
 */
export function buildLevelTree(items: TreeNode[]): TreeNode[] {
	const treeNodes: TreeNode[] = [];
	if (items === undefined || items.length === 0) {
		return treeNodes;
	}
	const levelNodeMap: Record<string, TreeNode> = {};
	items.forEach((node, index) => {
		const level = node.level || 1;
		if (index === 0 || level === 1) {
			treeNodes.push(node);
			Object.keys(levelNodeMap).forEach((key) => delete levelNodeMap[key]);
			levelNodeMap['L1'] = node;
		} else if (level > 1 && index > 0) {
			let parent: TreeNode | undefined;
			for (let l = level - 1; l >= 0; l--) {
				if (levelNodeMap[`L${l}`]) {
					parent = levelNodeMap[`L${l}`];
					break;
				}
			}
			if (parent) {
				parent.children = parent.children || [];
				node.level = (parent.level || 1) + 1;
				parent.children.push(node);
				levelNodeMap[`L${level}`] = node;
			}
		}
	});
	return treeNodes;
}

/**
 * Build a map from node id to parent id.
 */
export function findTreeIdPidMap<T extends TreeNode>(
	children: T[]
): SvelteMap<string | number, string | number | ''> {
	return new SvelteMap(toIdPid(children, ''));
}

function toIdPid<T extends TreeNode>(
	children: T[] | undefined | null,
	pid: string | number | ''
): [string | number, string | number | ''][] {
	if (!children) return [];
	return children
		.map((node) => [[[node.id, pid]].concat(toIdPid(node.children as T[], node.id))].flat())
		.flat() as [string | number, string | number | ''][];
}

/**
 * Flatten tree nodes into a single list and remove children property.
 */
export function flattenItems<T extends TreeNode>(children: T[]): Omit<T, 'children'>[] {
	let items: (T | Omit<T, 'children'>)[] = [];
	children.forEach((node) => {
		items.push({ ...node.datas, ...node } as T);
		if (Array.isArray(node.children)) {
			items = items.concat(flattenItems(node.children as T[]));
		}
	});
	return items.map((item) => {
		delete (item as TreeNode).children;
		return item;
	}) as Omit<T, 'children'>[];
}

/**
 * Add nodes to a tree under the given parent id.
 */
export function addChildrenToTree<T extends TreeNode>(
	tree: { nodes: T[] },
	pid: string | number | undefined,
	nodes: T[]
): void {
	if (!nodes || !nodes.length) return;

	if (pid) {
		const rootNodes = traverse(tree.nodes);
		const pNode = rootNodes.find((node) => node.id == pid);
		if (pNode) {
			pNode.children = (pNode.children || []).concat(nodes as TreeNode[]);
		}
		return;
	}

	const nodeMap = nodes.reduce<Record<string | number, T>>((map, node) => {
		map[node.id] = node;
		return map;
	}, {});

	tree.nodes = tree.nodes.map((node) => {
		if (nodeMap[node.id]) {
			node.children = (node.children || []).concat(nodeMap[node.id].children || []);
			delete nodeMap[node.id];
		}
		return node;
	});

	if (Object.keys(nodeMap).length) {
		tree.nodes = tree.nodes.concat(Object.values(nodeMap));
	}
}

/**
 * Build a tree from flat nodes using `pid` relationship.
 */
export function buildTree<T extends TreeNode>(nodes: T[]): T[] {
	const treeNodes: T[] = [];
	const nodeMap: Record<string | number, T> = {};
	nodes.forEach((node) => {
		nodeMap[node.id] = node;
	});

	nodes.forEach((node) => {
		const parentNode = nodeMap[node.pid as string | number];
		if (!parentNode) {
			treeNodes.push(node);
		} else {
			parentNode.children = parentNode.children || [];
			parentNode.children.push(node as TreeNode);
		}
	});
	return treeNodes;
}

/**
 * Build a tree from records using configurable id/pid attributes.
 */
export function buildTreeByPid<T, N extends TreeNode>(
	records: T[],
	idAttr: keyof T = 'id' as keyof T,
	pidAttr: keyof T = 'pid' as keyof T,
	toNode: (record: T) => N
): N[] {
	const nodeMap: Record<string | number, N> = {};
	records.forEach((record) => {
		nodeMap[record[idAttr] as string | number] = toNode(record);
	});
	const roots: N[] = [];
	records.forEach((record) => {
		if (!record[pidAttr]) {
			roots.push(nodeMap[record[idAttr] as string | number]);
		} else {
			const parent = nodeMap[record[pidAttr] as string | number];
			if (parent) {
				parent.children = parent.children || [];
				parent.children.push(nodeMap[record[idAttr] as string | number] as TreeNode);
			}
		}
	});
	return roots;
}

/**
 * Fuzzy search tree nodes and keep matched parents (with group filter).
 */
export function findTreeNodeWithParentAndGroup<T extends TreeNode>(
	children: T[] | undefined | null,
	term: string,
	group: string
): T[] {
	if (!children) return [];
	const newNodes: T[] = [];
	children.forEach((element) => {
		if (element.text?.indexOf(term) > -1 && element.group == group) {
			const ab = findTreeNodeWithParentAndGroup(element.children as T[], term, group);
			newNodes.push({ ...element, loaded: true, expanded: true, children: ab });
		} else if (element.children && element.children.length > 0) {
			const ab = findTreeNodeWithParentAndGroup(element.children as T[], term, group);
			if (ab && ab.length > 0) {
				newNodes.push({ ...element, loaded: true, expanded: true, children: ab });
			}
		}
	});
	return newNodes;
}

/**
 * Fuzzy search tree nodes and keep matched parents.
 */
export function findTreeNodeWithParent<T extends TreeNode>(
	children: T[] | undefined | null,
	term: string
): T[] {
	if (!children) return [];
	const newNodes: T[] = [];
	children.forEach((element) => {
		if (element.text?.indexOf(term) > -1) {
			const ab = findTreeNodeWithParent(element.children as T[], term);
			newNodes.push({ ...element, expanded: true, children: ab });
		} else if (element.children && element.children.length > 0) {
			const ab = findTreeNodeWithParent(element.children as T[], term);
			if (ab && ab.length > 0) {
				newNodes.push({ ...element, expanded: true, children: ab });
			}
		}
	});
	return newNodes;
}

/**
 * Sort nodes by `datas.num`.
 */
export function sortByNum(node1: TreeNode, node2: TreeNode): number {
	const num1 = (node1.datas?.num as number | undefined) ?? 0;
	const num2 = (node2.datas?.num as number | undefined) ?? 0;
	return num1 - num2;
}

/**
 * Find the max `datas.num` under a parent (or all roots) and add 0.5.
 */
export function findMaxNum<T extends TreeNode>(nodes: T[], pid?: string | number): number {
	let targetNodes = nodes;
	if (pid) {
		const parent = findTreeNode(nodes, pid);
		targetNodes = parent ? ((parent.children as T[]) ?? []) : [];
	}
	const max = targetNodes
		? targetNodes.reduce((maxValue, node) => {
				if (node.datas && node.datas.num) {
					return Math.max(maxValue, node.datas.num as number);
				}
				return maxValue;
			}, 0)
		: 1;
	return max + 0.5;
}

/**
 * Compute the next insert num between the target node and its next sibling.
 */
export function findNextNum<T extends TreeNode>(nodes: T[], rid: string | number): number {
	const node = findTreeNode(nodes, rid);
	if (!node) return 1;
	const nextNode = findNextNode(nodes, rid, node.parent ? node.parent.id : node.pid);
	if (!nextNode) {
		return ((node.datas?.num as number | undefined) || 1) + 0.5;
	}
	return (
		(((node.datas?.num as number | undefined) || 0) +
			((nextNode.datas?.num as number | undefined) || 0)) /
		2
	);
}

/**
 * Compute the previous insert num between the target node and its previous sibling.
 */
export function findPrevNum<T extends TreeNode>(nodes: T[], rid: string | number): number {
	const node = findTreeNode(nodes, rid);
	if (!node) return 1;
	const prevNode = findPrevNode(nodes, rid, node.parent ? node.parent.id : node.pid);
	if (!prevNode) {
		return ((node.datas?.num as number | undefined) || 1) - 0.5;
	}
	return (
		(((node.datas?.num as number | undefined) || 0) +
			((prevNode.datas?.num as number | undefined) || 0)) /
		2
	);
}

/**
 * Find nodes with the same name under the given parent id.
 */
export function findSameNameNodeWhitPid<T extends TreeNode>(
	treeNodes: T[],
	pid: string | number,
	name: string
): T[] {
	let children = treeNodes;
	if (`${pid}`.length > 0) {
		const findResult = findTreeNode(treeNodes, pid);
		if (findResult) {
			children = (findResult.children as T[]) || [];
		} else {
			return [];
		}
	}
	return children.filter((item) => item.text === name);
}

/**
 * Custom recursive find: return the first node matching the predicate.
 */
export function customFindNode<T extends TreeNode>(
	children: T[],
	diffFunc: (node: T) => boolean
): T | undefined {
	for (const child of children) {
		if (diffFunc(child)) return child;
		if (child.children) {
			const node = customFindNode(child.children as T[], diffFunc);
			if (node) return node;
		}
	}
	return undefined;
}

/**
 * Custom recursive find: return all nodes matching the predicate.
 */
export function customFindNodes<T extends TreeNode>(
	children: T[],
	diffFunc: (node: T) => boolean
): T[] {
	const nodes: T[] = [];
	for (const child of children) {
		if (diffFunc(child)) nodes.push(child);
		if (child.children) {
			const childNodes = customFindNodes(child.children as T[], diffFunc);
			if (childNodes.length) nodes.push(...childNodes);
		}
	}
	return nodes;
}

/**
 * Custom recursive find: return the path to the first node matching the predicate.
 */
export function customFindPathNodes<T extends TreeNode>(
	children: T[],
	diffFunc: (node: T) => boolean
): T[] {
	const path: T[] = [];
	for (const child of children) {
		if (diffFunc(child)) {
			path.push(child);
			break;
		}
		if (child.children) {
			const nodes = customFindPathNodes(child.children as T[], diffFunc);
			if (nodes.length) {
				path.push(child);
				path.push(...nodes);
			}
		}
	}
	return path;
}

/**
 * Build a path array from root to the target node.
 */
export function buildNodePath<T extends TreeNode>(
	children: T[],
	nodeId: string | number,
	getter: (node: T) => string | number = (node) => node.text
): (string | number)[] {
	const path: (string | number)[] = [];
	for (const item of children) {
		if (item.id == nodeId) {
			path.push(getter(item));
		} else if (Array.isArray(item.children)) {
			const subPath = buildNodePath(item.children as T[], nodeId, getter);
			if (subPath.length) {
				path.push(getter(item));
				path.push(...subPath);
			}
		}
	}
	return path;
}

/**
 * Find a node by its path from root.
 */
export function findNodeByPath<T extends TreeNode>(
	children: T[],
	path: (string | number)[],
	getter: (node: T) => string | number = (node) => node.text
): T | undefined {
	if (path.length === 0) return undefined;
	const node = children.find((node) => getter(node) === path[0]);
	if (node && path.length > 1) {
		return findNodeByPath((node.children as T[]) || [], path.slice(1), getter);
	}
	return node;
}

/**
 * Set expanded state for nodes and their ancestors.
 */
export function expandNodes<T extends TreeNode>(
	children: T[],
	expandedIds: (string | number)[]
): T[] {
	children.forEach((node) => {
		node.expanded = expandedIds.includes(node.id);
		if (node.children) {
			node.children = expandNodes(node.children as T[], expandedIds);
			if (node.children.some((child) => child.expanded)) {
				node.expanded = true;
			}
		}
	});
	return children;
}

/**
 * Expand root nodes.
 * @param isOnlyFirst - Expand only the first root when there are multiple roots.
 */
export function expandNodesRoot<T extends TreeNode>(children: T[], isOnlyFirst: boolean): T[] {
	children.forEach((node, index) => {
		if (index === 0) {
			node.expanded = true;
		} else if (!isOnlyFirst) {
			node.expanded = true;
		}
	});
	return children;
}
