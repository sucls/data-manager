/**
 * ============================================================
 * 采集工具类型管理器
 *
 * 全局单例，管理所有注册的采集类型插件。
 * 新增采集类型只需调用 register() 即可。
 * ============================================================
 */
import type { CollectionTypePlugin } from './types';

class CollectionTypeManager {
	/** 插件注册表 */
	private plugins = $state<Map<string, CollectionTypePlugin>>(new Map());

	/**
	 * 注册一个采集类型插件
	 * 如果 type 已存在则覆盖
	 */
	register(plugin: CollectionTypePlugin): void {
		this.plugins.set(plugin.type, plugin);
	}

	/**
	 * 获取指定类型的插件
	 */
	get(type: string): CollectionTypePlugin | undefined {
		return this.plugins.get(type);
	}

	/**
	 * 获取所有已注册的插件
	 */
	getAll(): CollectionTypePlugin[] {
		return Array.from(this.plugins.values());
	}

	/**
	 * 获取所有已注册的类型标识列表
	 */
	getTypes(): string[] {
		return Array.from(this.plugins.keys());
	}

	/**
	 * 移除指定类型的插件
	 */
	unregister(type: string): boolean {
		return this.plugins.delete(type);
	}
}

/** 全局单例 */
export const collectionTypeManager = new CollectionTypeManager();
