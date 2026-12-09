/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {ChevronDown, ChevronLeft, ChevronRight} from 'lucide-react';
import {
	type Bounds,
	type CalendarView,
	type DateRange,
	type Mode,
	monthCells,
	navBlocked,
	paneTitle,
	pickBounds,
	type PickCell,
	rangeCells,
	WEEKDAYS,
	yearCells,
} from './calendar';

export type PaneState = { mode: Mode; year: number };

export const DAY_MODE: PaneState = {mode: 'day', year: 0};

export const cx = (...names: Array<string | false | null | undefined>) => names.filter(Boolean).join(' ');

export interface CalendarPaneProps {
	side: 'left' | 'right' | 'single';
	view: CalendarView;
	state: PaneState;
	draft: DateRange;
	hover: Date | null;
	bounds: Bounds;
	maxDays: number | null;
	focusIso: string;
	onState: (state: PaneState) => void;
	onShift: (dir: number) => void;
	onMonth: (y: number, m: number) => void;
	onPick: (date: Date) => void;
	onHover: (date: Date | null) => void;
	onFocusDay: (date: Date) => void;
	registerCell: (iso: string, node: HTMLButtonElement | null) => void;
}

export default function CalendarPane({side, view, state, draft, hover, bounds, maxDays, focusIso, onState, onShift, onMonth, onPick, onHover, onFocusDay, registerCell}: CalendarPaneProps) {
	const limits = pickBounds(bounds, draft, maxDays);
	const {mode, year} = state;
	const title = paneTitle(view, mode, year);

	const step = (dir: number) => {
		if (mode === 'day') onShift(dir);
		else onState({mode, year: year + dir * (mode === 'month' ? 1 : 12)});
	};

	const navButton = (dir: number) => {
		const blocked = mode === 'day' ? navBlocked(view, 'day', dir, limits) : navBlocked({y: year, m: 0}, mode, dir, limits);
		const unit = mode === 'day' ? 'month' : mode === 'month' ? 'year' : '12 years';
		const narrowOnly = mode === 'day' && ((side === 'left' && dir > 0) || (side === 'right' && dir < 0));
		return (
				<button
						type="button"
						className={cx('range-picker__nav', narrowOnly && 'range-picker__nav--narrow', blocked && 'is-disabled')}
						aria-label={`${dir < 0 ? 'Previous' : 'Next'} ${unit}`}
						aria-disabled={blocked || undefined}
						onClick={() => !blocked && step(dir)}
				>
					{dir < 0 ? <ChevronLeft size={18}/> : <ChevronRight size={18}/>}
				</button>
		);
	};

	const picks = (cells: PickCell[], choose: (value: number) => void) => (
			<div className="range-picker__grid">
				{cells.map((cell) => (
						<button
								key={cell.value}
								type="button"
								aria-label={cell.label}
								aria-disabled={cell.disabled || undefined}
								aria-pressed={cell.selected}
								className={cx('range-picker__pick', cell.current && 'is-today', cell.selected && 'is-selected',
										cell.disabled && 'is-disabled')}
								onClick={() => !cell.disabled && choose(cell.value)}
						>
							{cell.text}
						</button>
				))}
			</div>
	);

	const body = () => {
		if (mode === 'month') return picks(monthCells(year, draft.start, limits), (m) => onMonth(year, m));
		if (mode === 'year') return picks(yearCells(year, draft.start, limits), (y) => onState({mode: 'month', year: y}));
		return (
				<>
					<div className="range-picker__week" aria-hidden>
						{WEEKDAYS.map((day) => <span key={day}>{day}</span>)}
					</div>
					<div className="range-picker__days" onMouseLeave={() => onHover(null)}>
						{rangeCells(view, draft, hover, bounds, maxDays).map((cell) => cell.blank
								? <span key={cell.iso} className="range-picker__blank"/>
								: (
										<button
												key={cell.iso}
												ref={(node) => registerCell(cell.iso, node)}
												type="button"
												data-day={cell.iso}
												tabIndex={cell.iso === focusIso ? 0 : -1}
												aria-label={cell.label}
												aria-disabled={cell.disabled || undefined}
												aria-pressed={cell.start || cell.end}
												className={cx(
														'range-picker__day',
														cell.today && 'is-today',
														cell.between && 'is-between',
														cell.start && 'is-start',
														cell.end && 'is-end',
														cell.disabled && 'is-disabled',
												)}
												onMouseEnter={() => onHover(cell.date)}
												onFocus={() => onFocusDay(cell.date)}
												onClick={() => !cell.disabled && onPick(cell.date)}
										>
											{cell.day}
										</button>
								))}
					</div>
				</>
		);
	};

	return (
			<div className={`range-picker__pane range-picker__pane--${side}`}>
				<div className="range-picker__head">
					{navButton(-1)}
					<button
							type="button"
							className={cx('range-picker__title', mode === 'year' && 'is-top')}
							aria-label={mode === 'day' ? `Choose month and year, ${title}` : mode === 'month' ? `Choose year, ${title}` : title}
							onClick={() => {
								if (mode === 'day') onState({mode: 'month', year: view.y});
								else if (mode === 'month') onState({mode: 'year', year});
							}}
					>
						{title}
						{mode === 'year' ? null : <ChevronDown size={16}/>}
					</button>
					{navButton(1)}
				</div>
				{body()}
			</div>
	);
}
