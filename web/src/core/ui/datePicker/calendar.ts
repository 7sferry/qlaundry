/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export const MONTHS = ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
export const MONTHS_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
export const WEEKDAYS = ['Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa', 'Su'];

export const MESSAGES = {
	partial: 'Enter the full date as DD/MM/YYYY.',
	invalid: 'That date does not exist. Use DD/MM/YYYY.',
};

export type Mode = 'day' | 'month' | 'year';
export type CalendarView = { y: number; m: number };
export type Bounds = { min: Date | null; max: Date | null };
export type Range = [Date | null, Date | null];
export type Notes = { min?: string; max?: string };

export type DayCell = {
	date: Date;
	iso: string;
	day: number;
	label: string;
	outside: boolean;
	today: boolean;
	selected: boolean;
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

export type Typed = { kind: 'empty' | 'partial' | 'invalid' | 'outside' | 'ok'; date: Date | null };

export type Box = { x: number; y: number; width: number; height: number };
export type Size = { width: number; height: number };

const MIN_YEAR = 1;
const MAX_YEAR = 9999;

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

export function shiftIso(iso: string, days: number): string {
	const date = fromIso(iso);
	return date ? toIso(addDays(date, days)) : '';
}

export function validDate(y: number, m: number, d: number): Date | null {
	if (y < MIN_YEAR || y > MAX_YEAR || m < 0 || m > 11 || d < 1) return null;
	const date = makeDate(y, m, d);
	return date.getMonth() === m && date.getDate() === d ? date : null;
}

export function fromIso(value: unknown): Date | null {
	if (value instanceof Date) {
		return isNaN(value.getTime()) ? null : makeDate(value.getFullYear(), value.getMonth(), value.getDate());
	}
	const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(String(value ?? '').trim());
	return match ? validDate(+match[1], +match[2] - 1, +match[3]) : null;
}

export function parseDisplay(text: string): Date | null {
	const match = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(text);
	return match ? validDate(+match[3], +match[2] - 1, +match[1]) : null;
}

export function parseLoose(text: string): Date | null {
	const value = text.trim();
	let match = /^(\d{4})-(\d{1,2})-(\d{1,2})/.exec(value);
	if (match) return validDate(+match[1], +match[2] - 1, +match[3]);
	match = /^(\d{1,2})\D(\d{1,2})\D(\d{4})$/.exec(value);
	if (match) return validDate(+match[3], +match[2] - 1, +match[1]);
	match = /^(\d{2})(\d{2})(\d{4})$/.exec(value);
	if (match) return validDate(+match[3], +match[2] - 1, +match[1]);
	return null;
}

export function formatDigits(digits: string, trailing: boolean): string {
	let out = digits.slice(0, 2);
	if (digits.length > 2) out += '/' + digits.slice(2, 4);
	else if (trailing && digits.length === 2) out += '/';
	if (digits.length > 4) out += '/' + digits.slice(4, 8);
	else if (trailing && digits.length === 4) out += '/';
	return out;
}

export function maskInput(previous: string, next: string): string {
	const deleting = next.length < previous.length;
	let digits = next.replace(/\D/g, '');
	if (deleting && digits === previous.replace(/\D/g, '')) digits = digits.slice(0, -1);
	if (!deleting) {
		if (digits.length === 1 && digits > '3') digits = '0' + digits;
		if (digits.length === 3 && digits[2] > '1') digits = digits.slice(0, 2) + '0' + digits[2];
	}
	return formatDigits(digits.slice(0, 8), !deleting);
}

export function inBounds(d: Date, bounds: Bounds): boolean {
	return !(bounds.min && d < bounds.min) && !(bounds.max && d > bounds.max);
}

export function clampDate(d: Date, bounds: Bounds): Date {
	if (bounds.min && d < bounds.min) return bounds.min;
	if (bounds.max && d > bounds.max) return bounds.max;
	return d;
}

export function readTyped(text: string, bounds: Bounds): Typed {
	if (!text) return {kind: 'empty', date: null};
	if (text.length < 10) return {kind: 'partial', date: null};
	const date = parseDisplay(text);
	if (!date) return {kind: 'invalid', date: null};
	return {kind: inBounds(date, bounds) ? 'ok' : 'outside', date};
}

export function boundsMessage(bounds: Bounds, notes: Notes = {}): string {
	const {min, max} = bounds;
	if (min && max) return `Pick a date from ${toDisplay(min)} to ${toDisplay(max)}.`;
	if (min) return `Must be on or after ${notes.min || 'the earliest date'} (${toDisplay(min)}).`;
	if (max) return `Must be on or before ${notes.max || 'the latest date'} (${toDisplay(max)}).`;
	return '';
}

const spanOutside = (first: Date, last: Date, bounds: Bounds) =>
		(!!bounds.min && last < bounds.min) || (!!bounds.max && first > bounds.max);

const yearOutside = (y: number) => y < MIN_YEAR || y > MAX_YEAR;

export const yearStart = (y: number): number => Math.floor(y / 12) * 12;

export function focusInView(focus: Date, view: CalendarView): Date {
	if (focus.getFullYear() === view.y && focus.getMonth() === view.m) return focus;
	return makeDate(view.y, view.m, Math.min(focus.getDate(), daysInMonth(view.y, view.m)));
}

export function dayCells(view: CalendarView, selected: Date | null, bounds: Bounds, range: Range = [null, null]): DayCell[] {
	const first = makeDate(view.y, view.m, 1);
	const offset = (first.getDay() + 6) % 7;
	const now = today();
	const [from, to] = range;
	const full = !!from && !!to && from <= to;
	return Array.from({length: 42}, (_, i) => {
		const date = addDays(first, i - offset);
		const disabled = !inBounds(date, bounds) || yearOutside(date.getFullYear());
		const isToday = sameDay(date, now);
		return {
			date,
			iso: toIso(date),
			day: date.getDate(),
			label: `${date.getDate()} ${MONTHS[date.getMonth()]} ${date.getFullYear()}${isToday ? ', today' : ''}${disabled ? ', not available' : ''}`,
			outside: date.getMonth() !== view.m,
			today: isToday,
			selected: sameDay(date, selected),
			start: full && sameDay(date, from),
			end: full && sameDay(date, to),
			between: full && date > from! && date < to!,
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

export function shiftView(view: CalendarView, mode: Mode, dir: number): CalendarView {
	if (mode === 'day') {
		const first = makeDate(view.y, view.m + dir, 1);
		return {y: first.getFullYear(), m: first.getMonth()};
	}
	return {y: view.y + dir * (mode === 'month' ? 1 : 12), m: view.m};
}

export function navBlocked(view: CalendarView, mode: Mode, dir: number, bounds: Bounds): boolean {
	const next = shiftView(view, mode, dir);
	if (mode === 'day') {
		return yearOutside(next.y) || spanOutside(makeDate(next.y, next.m, 1), makeDate(next.y, next.m + 1, 0), bounds);
	}
	if (mode === 'month') {
		return yearOutside(next.y) || spanOutside(makeDate(next.y, 0, 1), makeDate(next.y, 11, 31), bounds);
	}
	const start = yearStart(next.y);
	if (yearOutside(start) && yearOutside(start + 11)) return true;
	return spanOutside(makeDate(Math.max(start, MIN_YEAR), 0, 1), makeDate(Math.min(start + 11, MAX_YEAR), 11, 31), bounds);
}

export function viewTitle(view: CalendarView, mode: Mode): string {
	if (mode === 'day') return `${MONTHS[view.m]} ${view.y}`;
	if (mode === 'month') return String(view.y);
	const start = yearStart(view.y);
	return `${start} – ${start + 11}`;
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

export const GRID_STEP: Record<string, number> = {ArrowLeft: -1, ArrowRight: 1, ArrowUp: -3, ArrowDown: 3};

export function outOfView(anchor: Box, screen: Size): boolean {
	return anchor.y + anchor.height < 0 || anchor.y > screen.height;
}
