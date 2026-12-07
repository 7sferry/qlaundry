/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {describe, expect, it} from 'vitest';
import {
	boundsMessage,
	dayCells,
	fromIso,
	makeDate,
	maskInput,
	navBlocked,
	parseLoose,
	readTyped,
	shiftIso,
	toDisplay,
} from './calendar';

describe('maskInput', () => {
	it('adds the slashes while typing', () => {
		expect(maskInput('0', '07')).toBe('07/');
		expect(maskInput('07/1', '07/12')).toBe('07/12/');
	});

	it('pads a day that can only be one digit', () => {
		expect(maskInput('', '5')).toBe('05/');
	});

	it('pads a month that can only be one digit', () => {
		expect(maskInput('07/', '07/4')).toBe('07/04/');
	});

	it('removes the digit before a slash on backspace', () => {
		expect(maskInput('07/', '07')).toBe('0');
	});
});

describe('parseLoose', () => {
	it('reads pasted ISO, slashed and bare dates', () => {
		expect(toDisplay(parseLoose('2026-12-07'))).toBe('07/12/2026');
		expect(toDisplay(parseLoose('7-12-2026'))).toBe('07/12/2026');
		expect(toDisplay(parseLoose('07122026'))).toBe('07/12/2026');
	});

	it('rejects a day that does not exist', () => {
		expect(parseLoose('2026-02-30')).toBeNull();
	});
});

describe('readTyped', () => {
	const bounds = {min: fromIso('2026-12-01'), max: fromIso('2026-12-31')};

	it('waits for the full date', () => {
		expect(readTyped('07/12', bounds).kind).toBe('partial');
	});

	it('flags an impossible date', () => {
		expect(readTyped('31/11/2026', bounds).kind).toBe('invalid');
	});

	it('flags a date outside the bounds', () => {
		expect(readTyped('30/11/2026', bounds).kind).toBe('outside');
	});

	it('accepts a date inside the bounds', () => {
		expect(readTyped('07/12/2026', bounds)).toEqual({kind: 'ok', date: makeDate(2026, 11, 7)});
	});
});

describe('shiftIso', () => {
	it('moves across a leap day', () => {
		expect(shiftIso('2028-02-28', 1)).toBe('2028-02-29');
		expect(shiftIso('2025-12-02', 365)).toBe('2026-12-02');
	});

	it('returns empty for an empty date', () => {
		expect(shiftIso('', 3)).toBe('');
	});
});

describe('dayCells', () => {
	it('starts the grid on Monday and marks the range', () => {
		const cells = dayCells({y: 2026, m: 11}, fromIso('2026-12-10'), {min: null, max: null},
				[fromIso('2026-12-03'), fromIso('2026-12-10')]);

		expect(cells).toHaveLength(42);
		expect(cells[0].iso).toBe('2026-11-30');
		expect(cells.find((c) => c.iso === '2026-12-03')?.start).toBe(true);
		expect(cells.find((c) => c.iso === '2026-12-05')?.between).toBe(true);
		expect(cells.find((c) => c.iso === '2026-12-10')).toMatchObject({end: true, selected: true});
	});

	it('disables days outside the bounds', () => {
		const cells = dayCells({y: 2026, m: 11}, null, {min: fromIso('2026-12-05'), max: null});

		expect(cells.find((c) => c.iso === '2026-12-04')?.disabled).toBe(true);
		expect(cells.find((c) => c.iso === '2026-12-05')?.disabled).toBe(false);
	});
});

describe('navBlocked', () => {
	it('blocks moving to a month entirely past the max', () => {
		expect(navBlocked({y: 2026, m: 11}, 'day', 1, {min: null, max: fromIso('2026-12-31')})).toBe(true);
		expect(navBlocked({y: 2026, m: 11}, 'day', -1, {min: null, max: fromIso('2026-12-31')})).toBe(false);
	});
});

describe('boundsMessage', () => {
	it('names both ends when both are set', () => {
		expect(boundsMessage({min: fromIso('2026-01-01'), max: fromIso('2026-12-31')}))
				.toBe('Pick a date from 01/01/2026 to 31/12/2026.');
	});

	it('uses the note for a single bound', () => {
		expect(boundsMessage({min: fromIso('2026-12-01'), max: null}, {min: 'the start date'}))
				.toBe('Must be on or after the start date (01/12/2026).');
	});
});
