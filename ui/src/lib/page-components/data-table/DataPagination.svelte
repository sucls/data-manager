<script lang="ts">
	import { Button } from '$lib/components/ui/button';
	import * as Pagination from '$lib/components/ui/pagination';
	import ChevronLeftIcon from '@lucide/svelte/icons/chevron-left';
	import ChevronRightIcon from '@lucide/svelte/icons/chevron-right';
	import ChevronsLeftIcon from '@lucide/svelte/icons/chevrons-left';
	import ChevronsRightIcon from '@lucide/svelte/icons/chevrons-right';

	interface Props {
		pageIndex?: number;
		total: number;
		pageSize?: number;
		showTotal?: boolean;
		onChange?: (pageIndex: number) => void;
	}

	let { pageIndex = 1, total, pageSize = 10, showTotal = false, onChange }: Props = $props();

	const totalPages = $derived(Math.max(1, Math.ceil(total / pageSize)));

	function goTo(target: number) {
		const next = Math.min(totalPages, Math.max(1, target));
		onChange?.(next);
	}
</script>

<div class="flex items-center gap-3">
	{#if showTotal}
		<span class="text-sm text-muted-foreground">
			共 <span class="font-medium text-foreground">{total}</span> 条
		</span>
	{/if}

	<Pagination.Root
		count={total}
		perPage={pageSize}
		page={pageIndex}
		siblingCount={1}
		onPageChange={goTo}
	>
		{#snippet children({ pages, currentPage })}
			<Pagination.Content>
				<Pagination.Item>
					<Button
						variant="ghost"
						size="icon"
						title="首页"
						onclick={() => goTo(1)}
						disabled={pageIndex <= 1}
					>
						<ChevronsLeftIcon class="size-4" />
					</Button>
				</Pagination.Item>
				<Pagination.Item>
					<Button
						variant="ghost"
						size="icon"
						title="上一页"
						onclick={() => goTo(pageIndex - 1)}
						disabled={pageIndex <= 1}
					>
						<ChevronLeftIcon class="size-4" />
					</Button>
				</Pagination.Item>

				{#each pages as p (p.key)}
					{#if p.type === 'ellipsis'}
						<Pagination.Item>
							<Pagination.Ellipsis />
						</Pagination.Item>
					{:else}
						<Pagination.Item>
							<Pagination.Link page={p} isActive={currentPage === p.value}>
								{p.value}
							</Pagination.Link>
						</Pagination.Item>
					{/if}
				{/each}

				<Pagination.Item>
					<Button
						variant="ghost"
						size="icon"
						title="下一页"
						onclick={() => goTo(pageIndex + 1)}
						disabled={pageIndex >= totalPages}
					>
						<ChevronRightIcon class="size-4" />
					</Button>
				</Pagination.Item>
				<Pagination.Item>
					<Button
						variant="ghost"
						size="icon"
						title="末页"
						onclick={() => goTo(totalPages)}
						disabled={pageIndex >= totalPages}
					>
						<ChevronsRightIcon class="size-4" />
					</Button>
				</Pagination.Item>
			</Pagination.Content>
		{/snippet}
	</Pagination.Root>
</div>
