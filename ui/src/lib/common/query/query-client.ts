import { QueryClient } from '@tanstack/svelte-query';
import { browser } from '$app/environment';

export const queryClient = new QueryClient({
	defaultOptions: {
		queries: {
			staleTime: 1000 * 30,
			refetchOnWindowFocus: browser,
			retry: 1
		}
	}
});
