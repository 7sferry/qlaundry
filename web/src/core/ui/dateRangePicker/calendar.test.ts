/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {describe, expect, it} from 'vitest';
import {
	compareMoments,
	formatMoment,
	formatRange,
	fromIso,
	fromLocal,
	makeDate,
	navBlocked,
	pickBounds,
	pickDate,
	presetAllowed,
	presetRanges,
	rangeCells,
	rangeDays,
	toLocal,
	viewFor,
} from './calendar';

const d = (iso: string) => fromIso(iso)!;
const open = {min: null, max: null};

describe('pickDate', () => {
	it('starts a range on the first click', () => {
		expect(pickDate({start: null, end: null}, d('2026-12-03'))).toEqual({start: d('2026-12-03'), end: null});
	});

	it('ends the range on the second click', () => {
		expect(pickDate({start: d('2026-12-03'), end: null}, d('2026-12-10')))
				.toEqual({start: d('2026-12-03'), end: d('2026-12-10')});
	});

	it('allows a one-day range', () => {
		expect(pickDate({start: d('2026-12-03'), end: null}, d('2026-12-03')))
				.toEqual({start: d('2026-12-03'), end: d('2026-12-03')});
	});

	it('restarts when the second click is before the start', () => {
		expect(pickDate({start: d('2026-12-10'), end: null}, d('2026-12-03'))).toEqual({start: d('2026-12-03'), end: null});
	});

	it('restarts after a complete range', () => {
		expect(pickDate({start: d('2026-12-03'), end: d('2026-12-10')}, d('2026-12-20')))
				.toEqual({start: d('2026-12-20'), end: null});
	});
});

describe('pickBounds', () => {
	it('caps the end at maxDays from the start while picking the end', () => {
		expect(pickBounds(open, {start: d('2025-12-02'), end: null}, 366).max).toEqual(d('2026-12-02'));
	});

	it('keeps a tighter max', () => {
		expect(pickBounds({min: null, max: d('2026-01-01')}, {start: d('2025-12-02'), end: null}, 366).max)
				.toEqual(d('2026-01-01'));
	});

	it('leaves the bounds alone when no end is being picked', () => {
		expect(pickBounds(open, {start: null, end: null}, 366)).toBe(open);
	});
});

describe('rangeDays', () => {
	it('counts both ends', () => {
		expect(rangeDays(d('2026-12-01'), d('2026-12-01'))).toBe(1);
		expect(rangeDays(d('2025-12-02'), d('2026-12-02'))).toBe(366);
	});
});

describe('rangeCells', () => {
	it('starts on Monday and blanks days of other months', () => {
		const cells = rangeCells({y: 2026, m: 11}, {start: null, end: null}, null, open, null);

		expect(cells).toHaveLength(42);
		expect(cells[0]).toMatchObject({iso: '2026-11-30', blank: true});
		expect(cells[1]).toMatchObject({iso: '2026-12-01', blank: false});
	});

	it('marks a picked range', () => {
		const cells = rangeCells({y: 2026, m: 11}, {start: d('2026-12-03'), end: d('2026-12-10')}, null, open, null);

		expect(cells.find((c) => c.iso === '2026-12-03')?.start).toBe(true);
		expect(cells.find((c) => c.iso === '2026-12-05')?.between).toBe(true);
		expect(cells.find((c) => c.iso === '2026-12-10')?.end).toBe(true);
	});

	it('previews the range up to the hovered day', () => {
		const cells = rangeCells({y: 2026, m: 11}, {start: d('2026-12-03'), end: null}, d('2026-12-06'), open, null);

		expect(cells.find((c) => c.iso === '2026-12-05')?.between).toBe(true);
		expect(cells.find((c) => c.iso === '2026-12-06')?.end).toBe(true);
	});

	it('disables days past maxDays from the start', () => {
		const cells = rangeCells({y: 2026, m: 11}, {start: d('2026-12-01'), end: null}, null, open, 7);

		expect(cells.find((c) => c.iso === '2026-12-07')?.disabled).toBe(false);
		expect(cells.find((c) => c.iso === '2026-12-08')?.disabled).toBe(true);
	});
});

describe('presets', () => {
	it('builds the quick ranges from today', () => {
		const presets = presetRanges(makeDate(2026, 11, 8));

		expect(presets.find((p) => p.label === 'Last 7 days')).toMatchObject({start: d('2026-12-02'), end: d('2026-12-08')});
		expect(presets.find((p) => p.label === 'Last month')).toMatchObject({start: d('2026-11-01'), end: d('2026-11-30')});
	});

	it('refuses a preset longer than maxDays', () => {
		expect(presetAllowed({start: d('2026-01-01'), end: d('2026-12-08')}, open, 30)).toBe(false);
		expect(presetAllowed({start: d('2026-12-01'), end: d('2026-12-08')}, open, 30)).toBe(true);
	});
});

describe('viewFor', () => {
	it('shows the start month when the range fits in one month', () => {
		expect(viewFor({start: d('2026-12-01'), end: d('2026-12-08')})).toEqual({y: 2026, m: 11});
	});

	it('puts the end month on the right', () => {
		expect(viewFor({start: d('2026-01-01'), end: d('2026-12-08')})).toEqual({y: 2026, m: 10});
	});
});

describe('navBlocked', () => {
	it('blocks moving to a month entirely past the max', () => {
		expect(navBlocked({y: 2026, m: 11}, 'day', 1, {min: null, max: d('2026-12-31')})).toBe(true);
		expect(navBlocked({y: 2026, m: 11}, 'day', -1, {min: null, max: d('2026-12-31')})).toBe(false);
	});
});

describe('formatRange', () => {
	it('shows both ends', () => {
		expect(formatRange({start: d('2026-12-01'), end: d('2026-12-08')})).toBe('01/12/2026 – 08/12/2026');
	});
});

describe('fromLocal', () => {
	it('reads a local date-time', () => {
		expect(fromLocal('2026-12-08T14:05')).toEqual({date: d('2026-12-08'), time: {hour: 14, minute: 5}});
	});

	it('reads a date without a time', () => {
		expect(fromLocal('2026-12-08')).toEqual({date: d('2026-12-08'), time: null});
	});

	it('returns nothing for an empty or impossible value', () => {
		expect(fromLocal('')).toEqual({date: null, time: null});
		expect(fromLocal('2026-02-30T10:00')).toEqual({date: null, time: null});
	});
});

describe('toLocal and formatMoment', () => {
	it('round-trips through the datetime-local format', () => {
		expect(toLocal(d('2026-12-08'), {hour: 9, minute: 0})).toBe('2026-12-08T09:00');
	});

	it('formats for display', () => {
		expect(formatMoment(d('2026-12-08'), {hour: 23, minute: 59})).toBe('08/12/2026 23:59');
		expect(formatMoment(d('2026-12-08'), null)).toBe('08/12/2026');
	});
});

describe('compareMoments', () => {
	it('compares the time on the same day', () => {
		expect(compareMoments(d('2026-12-08'), {hour: 10, minute: 0}, d('2026-12-08'), {hour: 9, minute: 30})).toBeGreaterThan(0);
		expect(compareMoments(d('2026-12-08'), {hour: 9, minute: 0}, d('2026-12-08'), {hour: 9, minute: 0})).toBe(0);
	});

	it('lets the day win over the time', () => {
		expect(compareMoments(d('2026-12-07'), {hour: 23, minute: 0}, d('2026-12-08'), {hour: 1, minute: 0})).toBeLessThan(0);
	});
});

describe('future presets', () => {
	it('looks ahead from today', () => {
		const presets = presetRanges(makeDate(2026, 11, 8), 'future');

		expect(presets.find((p) => p.label === 'Next 7 days')).toMatchObject({start: d('2026-12-08'), end: d('2026-12-14')});
		expect(presets.find((p) => p.label === 'Next month')).toMatchObject({start: d('2027-01-01'), end: d('2027-01-31')});
	});

	it('has none when turned off', () => {
		expect(presetRanges(makeDate(2026, 11, 8), 'none')).toEqual([]);
	});
});
