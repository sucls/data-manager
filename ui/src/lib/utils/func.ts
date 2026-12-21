/**
 * 定时执行函数
 * @param fn
 * @param interval
 */
export const createIntervalFunc = (
	fn: TimerHandler,
	interval: number = 5000,
	autoStart: boolean = true
) => {
	let timer: number | undefined;
	const start = function () {
		timer = setInterval(() => {
			if (typeof fn === 'string' && fn in window) {
				window[`${fn}`]();
			} else if (fn instanceof Function) {
				fn();
			}
		}, interval);
		return this;
	};
	const stop = function () {
		timer && clearInterval(timer);
		return this;
	};
	const that = { start, stop };
	if (autoStart) {
		that.start();
	}
	return that;
};
