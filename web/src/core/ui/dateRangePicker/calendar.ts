/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export const MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
export const MONTHS_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
export const WEEKDAYS = ['Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa', 'Su'];

export type Mode = 'day' | 'month' | 'year';
export type PaneState = { mode: Mode; year: number };
export type CalendarView = { y: number; m: number };
export type Bounds = { min: Date | null; max: Date | null };
export type DateRange = { start: Date | null; end: Date | null };
export type FullRange = { start: Date; end: Date };

export type RangeCell = {
	date: Date;
	iso: string;
	day: number;
	label: string;
	blank: boolean;
	today: boolean;
	start: boolean;
	end: boolean;
	between: boolean;
	disabled: boolean;
};

export type PickCell = {
	value: number;
	text: string;
	label: string;
	current: boolean;
	selected: boolean;
	disabled: boolean;
};

export type Preset = { label: string } & FullRange;
export type PresetKind = 'past' | 'future' | 'none';
export type Time = { hour: number; minute: number };
export type Moment = { date: Date | null; time: Time | null };

export const START_OF_DAY: Time = {hour: 0, minute: 0};
export const END_OF_DAY: Time = {hour: 23, minute: 59};
export const DAY_MODE: PaneState = {mode: 'day', year: 0};

export const cx = (...names: Array<string | false | null | undefined>) => names.filter(Boolean).join(' ');

const MIN_YEAR = 1;
const MAX_YEAR = 9999;
const DAY_MS = 86_400_000;

const pad = (n: number) => String(n).padStart(2, '0');
const year4 = (d: Date) => String(d.getFullYear()).padStart(4, '0');

export function makeDate(y: number, m: number, d: number): Date {
	const date = new Date(2000, 0, 1);
	date.setFullYear(y, m, d);
	date.setHours(0, 0, 0, 0);
	return date;
}

export function today(): Date {
	const now = new Date();
	return makeDate(now.getFullYear(), now.getMonth(), now.getDate());
}

export const toIso = (d: Date | null): string => (d ? `${year4(d)}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}` : '');
export const toDisplay = (d: Date | null): string => (d ? `${pad(d.getDate())}/${pad(d.getMonth() + 1)}/${year4(d)}` : '');
export const sameDay = (a: Date | null, b: Date | null): boolean => !!a && !!b && a.getTime() === b.getTime();
export const daysInMonth = (y: number, m: number): number => makeDate(y, m + 1, 0).getDate();
export const addDays = (d: Date, n: number): Date => makeDate(d.getFullYear(), d.getMonth(), d.getDate() + n);

export function addMonths(d: Date, n: number): Date {
	const first = makeDate(d.getFullYear(), d.getMonth() + n, 1);
	const y = first.getFullYear();
	const m = first.getMonth();
	return makeDate(y, m, Math.min(d.getDate(), daysInMonth(y, m)));
}

export function validDate(y: number, m: number, d: number): Date | null {
	if (y < MIN_YEAR || y > MAX_YEAR || m < 0 || m > 11 || d < 1) return null;
	const date = makeDate(y, m, d);
	return date.getMonth() === m && date.getDate() === d ? date : null;
}

export function fromIso(value: unknown): Date | null {
	const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(String(value ?? '').trim());
	return match ? validDate(+match[1], +match[2] - 1, +match[3]) : null;
}

export function inBounds(d: Date, bounds: Bounds): boolean {
	return !(bounds.min && d < bounds.min) && !(bounds.max && d > bounds.max);
}

export function clampDate(d: Date, bounds: Bounds): Date {
	if (bounds.min && d < bounds.min) return bounds.min;
	if (bounds.max && d > bounds.max) return bounds.max;
	return d;
}

export function rangeDays(start: Date, end: Date): number {
	return Math.round((end.getTime() - start.getTime()) / DAY_MS) + 1;
}

export function pickBounds(bounds: Bounds, draft: DateRange, maxDays: number | null): Bounds {
	if (!draft.start || draft.end || !maxDays) return bounds;
	const limit = addDays(draft.start, maxDays - 1);
	return {min: bounds.min, max: bounds.max && bounds.max < limit ? bounds.max : limit};
}

export function pickDate(draft: DateRange, date: Date): DateRange {
	if (!draft.start || draft.end || date < draft.start) return {start: date, end: null};
	return {start: draft.start, end: date};
}

const yearOutside = (y: number) => y < MIN_YEAR || y > MAX_YEAR;

const spanOutside = (first: Date, last: Date, bounds: Bounds) =>
		(!!bounds.min && last < bounds.min) || (!!bounds.max && first > bounds.max);

export const yearStart = (y: number): number => Math.floor(y / 12) * 12;

export function rangeCells(view: CalendarView, draft: DateRange, hover: Date | null, bounds: Bounds,
                           maxDays: number | null): RangeCell[] {
	const first = makeDate(view.y, view.m, 1);
	const offset = (first.getDay() + 6) % 7;
	const now = today();
	const limits = pickBounds(bounds, draft, maxDays);
	const {start} = draft;
	const end = draft.end ?? (start && hover && hover > start && inBounds(hover, limits) ? hover : null);
	return Array.from({length: 42}, (_, i) => {
		const date = addDays(first, i - offset);
		const disabled = !inBounds(date, limits) || yearOutside(date.getFullYear());
		const isToday = sameDay(date, now);
		const isStart = sameDay(date, start);
		const isEnd = sameDay(date, end);
		return {
			date,
			iso: toIso(date),
			day: date.getDate(),
			label: `${date.getDate()} ${MONTHS[date.getMonth()]} ${date.getFullYear()}${isToday ? ', today' : ''}`
					+ `${isStart ? ', start of range' : ''}${isEnd ? ', end of range' : ''}${disabled ? ', not available' : ''}`,
			blank: date.getMonth() !== view.m,
			today: isToday,
			start: isStart,
			end: isEnd,
			between: !!start && !!end && date > start && date < end,
			disabled,
		};
	});
}

export function monthCells(y: number, selected: Date | null, bounds: Bounds): PickCell[] {
	const now = today();
	return MONTHS_SHORT.map((text, m) => ({
		value: m,
		text,
		label: `${MONTHS[m]} ${y}`,
		current: y === now.getFullYear() && m === now.getMonth(),
		selected: !!selected && selected.getFullYear() === y && selected.getMonth() === m,
		disabled: yearOutside(y) || spanOutside(makeDate(y, m, 1), makeDate(y, m + 1, 0), bounds),
	}));
}

export function yearCells(y: number, selected: Date | null, bounds: Bounds): PickCell[] {
	const start = yearStart(y);
	const now = today();
	return Array.from({length: 12}, (_, i) => {
		const value = start + i;
		return {
			value,
			text: String(value),
			label: String(value),
			current: value === now.getFullYear(),
			selected: !!selected && selected.getFullYear() === value,
			disabled: yearOutside(value) || spanOutside(makeDate(value, 0, 1), makeDate(value, 11, 31), bounds),
		};
	});
}

export function shiftMonth(view: CalendarView, dir: number): CalendarView {
	const first = makeDate(view.y, view.m + dir, 1);
	return {y: first.getFullYear(), m: first.getMonth()};
}

export function navBlocked(view: CalendarView, mode: Mode, dir: number, bounds: Bounds): boolean {
	if (mode === 'day') {
		const next = shiftMonth(view, dir);
		return yearOutside(next.y) || spanOutside(makeDate(next.y, next.m, 1), makeDate(next.y, next.m + 1, 0), bounds);
	}
	if (mode === 'month') {
		const y = view.y + dir;
		return yearOutside(y) || spanOutside(makeDate(y, 0, 1), makeDate(y, 11, 31), bounds);
	}
	const start = yearStart(view.y + dir * 12);
	if (yearOutside(start) && yearOutside(start + 11)) return true;
	return spanOutside(makeDate(Math.max(start, MIN_YEAR), 0, 1), makeDate(Math.min(start + 11, MAX_YEAR), 11, 31), bounds);
}

export function paneTitle(view: CalendarView, mode: Mode, year: number): string {
	if (mode === 'day') return `${MONTHS[view.m]} ${view.y}`;
	if (mode === 'month') return String(year);
	const start = yearStart(year);
	return `${start} – ${start + 11}`;
}

export function viewFor(range: FullRange): CalendarView {
	const {start, end} = range;
	if (start.getFullYear() === end.getFullYear() && start.getMonth() === end.getMonth()) {
		return {y: start.getFullYear(), m: start.getMonth()};
	}
	return shiftMonth({y: end.getFullYear(), m: end.getMonth()}, -1);
}

export function presetRanges(now: Date, kind: PresetKind = 'past'): Preset[] {
	const y = now.getFullYear();
	const m = now.getMonth();
	if (kind === 'none') return [];
	if (kind === 'future') {
		return [
			{label: 'Today', start: now, end: now},
			{label: 'Tomorrow', start: addDays(now, 1), end: addDays(now, 1)},
			{label: 'Next 7 days', start: now, end: addDays(now, 6)},
			{label: 'Next 30 days', start: now, end: addDays(now, 29)},
			{label: 'Rest of this month', start: now, end: makeDate(y, m + 1, 0)},
			{label: 'Next month', start: makeDate(y, m + 1, 1), end: makeDate(y, m + 2, 0)},
		];
	}
	return [
		{label: 'Today', start: now, end: now},
		{label: 'Yesterday', start: addDays(now, -1), end: addDays(now, -1)},
		{label: 'Last 7 days', start: addDays(now, -6), end: now},
		{label: 'Last 30 days', start: addDays(now, -29), end: now},
		{label: 'This month', start: makeDate(y, m, 1), end: now},
		{label: 'Last month', start: makeDate(y, m - 1, 1), end: makeDate(y, m, 0)},
		{label: 'This year', start: makeDate(y, 0, 1), end: now},
	];
}

export function presetAllowed(preset: FullRange, bounds: Bounds, maxDays: number | null): boolean {
	return inBounds(preset.start, bounds) && inBounds(preset.end, bounds)
			&& (!maxDays || rangeDays(preset.start, preset.end) <= maxDays);
}

export function moveFocus(focus: Date, key: string, shift: boolean): Date | null {
	const weekday = (focus.getDay() + 6) % 7;
	switch (key) {
		case 'ArrowLeft':
			return addDays(focus, -1);
		case 'ArrowRight':
			return addDays(focus, 1);
		case 'ArrowUp':
			return addDays(focus, -7);
		case 'ArrowDown':
			return addDays(focus, 7);
		case 'PageUp':
			return addMonths(focus, shift ? -12 : -1);
		case 'PageDown':
			return addMonths(focus, shift ? 12 : 1);
		case 'Home':
			return addDays(focus, -weekday);
		case 'End':
			return addDays(focus, 6 - weekday);
		default:
			return null;
	}
}

export function formatRange(range: DateRange): string {
	if (range.start && range.end) {
		return `${toDisplay(range.start)} – ${toDisplay(range.end)}`;
	}
	return range.start ? `${toDisplay(range.start)} – …` : '';
}

export const formatTime = (t: Time): string => `${pad(t.hour)}:${pad(t.minute)}`;

export function fromLocal(value: string | undefined): Moment {
	const match = /^(\d{4})-(\d{2})-(\d{2})(?:T(\d{2}):(\d{2}))?/.exec(String(value ?? '').trim());
	if (!match) return {date: null, time: null};
	const date = validDate(+match[1], +match[2] - 1, +match[3]);
	const hour = match[4] === undefined ? NaN : +match[4];
	const minute = match[5] === undefined ? NaN : +match[5];
	const time = hour >= 0 && hour < 24 && minute >= 0 && minute < 60 ? {hour, minute} : null;
	return {date, time: date ? time : null};
}

export const toLocal = (date: Date | null, time: Time): string => (date ? `${toIso(date)}T${formatTime(time)}` : '');

export function formatMoment(date: Date | null, time: Time | null): string {
	if (!date) return '';
	return time ? `${toDisplay(date)} ${formatTime(time)}` : toDisplay(date);
}

export function compareMoments(a: Date, at: Time, b: Date, bt: Time): number {
	const day = a.getTime() - b.getTime();
	if (day !== 0) return day;
	return at.hour * 60 + at.minute - (bt.hour * 60 + bt.minute);
}

export function currentTime(): Time {
	const now = new Date();
	return {hour: now.getHours(), minute: now.getMinutes()};
}
