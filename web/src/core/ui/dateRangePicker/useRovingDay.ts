/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type React from 'react';
import {useEffect, useRef, useState} from 'react';
import {type CalendarView, makeDate, moveFocus, sameDay, shiftMonth, toIso} from './calendar';

export interface RovingDay {
	focus: Date;
	focusIso: string;
	registerCell: (iso: string, node: HTMLButtonElement | null) => void;
	onFocusDay: (date: Date) => void;
	setFocus: (date: Date) => void;
	move: (e: React.KeyboardEvent) => Date | null;
}

export function useRovingDay(initial: Date, view: CalendarView, months: number, visible: (date: Date) => boolean,
                             setView: (view: CalendarView) => void): RovingDay {
	const [focus, setFocus] = useState<Date>(initial);
	const wantFocus = useRef(true);
	const cells = useRef<Record<string, HTMLButtonElement | null>>({});
	const focusIso = toIso(visible(focus) ? focus : makeDate(view.y, view.m, 1));

	useEffect(() => {
		if (!wantFocus.current) return;
		wantFocus.current = false;
		cells.current[focusIso]?.focus();
	});

	return {
		focus,
		focusIso,
		registerCell: (iso, node) => {
			cells.current[iso] = node;
		},
		onFocusDay: (date) => {
			if (!sameDay(date, focus)) setFocus(date);
		},
		setFocus,
		move: (e) => {
			if (!(e.target instanceof HTMLElement) || !e.target.dataset.day) return null;
			const next = moveFocus(focus, e.key, e.shiftKey);
			if (!next) return null;
			e.preventDefault();
			const last = shiftMonth(view, months - 1);
			if (next < makeDate(view.y, view.m, 1) || next > makeDate(last.y, last.m + 1, 0)) {
				const month = {y: next.getFullYear(), m: next.getMonth()};
				setView(next < focus ? month : shiftMonth(month, 1 - months));
			}
			setFocus(next);
			wantFocus.current = true;
			return next;
		},
	};
}
