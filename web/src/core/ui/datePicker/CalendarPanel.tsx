/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useEffect, useRef, useState} from 'react';
import {ChevronDown, ChevronLeft, ChevronRight} from 'lucide-react';
import {
	type Bounds,
	type CalendarView,
	clampDate,
	dayCells,
	focusInView,
	fromIso,
	GRID_STEP,
	inBounds,
	makeDate,
	type Mode,
	monthCells,
	moveFocus,
	navBlocked,
	type PickCell,
	type Range,
	shiftView,
	today,
	toDisplay,
	toIso,
	viewTitle,
	WEEKDAYS,
	yearCells,
} from './calendar';

export interface CalendarPanelProps {
	label: string;
	value: Date | null;
	bounds: Bounds;
	range: Range;
	jumpTo: string;
	focusRequest: number;
	panelRef?: React.Ref<HTMLDivElement>;
	onPick: (date: Date | null) => void;
	onClose: () => void;
	onLeave: () => void;
}

interface PanelButtonProps {
	label: string;
	onPress: () => void;
	className: string;
	disabled?: boolean;
	pressed?: boolean;
	focusable?: boolean;
	buttonRef?: (node: HTMLButtonElement | null) => void;
	onFocus?: () => void;
	onBlur?: () => void;
	children: React.ReactNode;
}

const cx = (...names: Array<string | false | null | undefined>) => names.filter(Boolean).join(' ');

function PanelButton({label, onPress, className, disabled = false, pressed, focusable = true, buttonRef, onFocus, onBlur, children}: PanelButtonProps) {
	return (
			<button
					ref={buttonRef}
					type="button"
					aria-label={label}
					aria-disabled={disabled || undefined}
					aria-pressed={pressed}
					tabIndex={focusable ? 0 : -1}
					onFocus={onFocus}
					onBlur={onBlur}
					onClick={() => {
						if (!disabled) onPress();
					}}
					className={cx(className, disabled && 'is-disabled')}
			>
				{children}
			</button>
	);
}

export default function CalendarPanel({label, value, bounds, range, jumpTo, focusRequest, panelRef, onPick, onClose, onLeave}: CalendarPanelProps) {
	const initial = value || clampDate(today(), bounds);
	const [mode, setMode] = useState<Mode>('day');
	const [view, setView] = useState<CalendarView>({y: initial.getFullYear(), m: initial.getMonth()});
	const [focus, setFocus] = useState<Date>(initial);
	const [seenJump, setSeenJump] = useState(jumpTo);
	const keyboard = useRef(focusRequest > 0);
	const wantFocus = useRef(focusRequest > 0);
	const cellFocused = useRef(false);
	const cells = useRef<Record<string, HTMLButtonElement | null>>({});
	const titleRef = useRef<HTMLButtonElement | null>(null);

	const shown = focusInView(focus, view);
	const focusKey = mode === 'day' ? toIso(shown) : mode === 'month' ? `m${view.m}` : `y${view.y}`;

	if (seenJump !== jumpTo) {
		setSeenJump(jumpTo);
		const date = fromIso(jumpTo);
		if (date) {
			setMode('day');
			setView({y: date.getFullYear(), m: date.getMonth()});
			setFocus(date);
		}
	}

	useEffect(() => {
		if (focusRequest <= 0) return;
		keyboard.current = true;
		wantFocus.current = true;
	}, [focusRequest]);

	useEffect(() => {
		if (!wantFocus.current) return;
		wantFocus.current = false;
		(cells.current[focusKey] || titleRef.current)?.focus();
	});

	const changeMode = (next: Mode) => {
		wantFocus.current = keyboard.current;
		setMode(next);
	};

	const onKeyDown = (e: React.KeyboardEvent) => {
		keyboard.current = true;
		if (e.key === 'Escape') {
			e.preventDefault();
			e.stopPropagation();
			onClose();
			return;
		}
		if (!cellFocused.current) return;
		if (mode === 'day') {
			const next = moveFocus(shown, e.key, e.shiftKey);
			if (!next) return;
			e.preventDefault();
			wantFocus.current = true;
			setFocus(next);
			setView({y: next.getFullYear(), m: next.getMonth()});
			return;
		}
		const step = GRID_STEP[e.key];
		if (!step) return;
		e.preventDefault();
		wantFocus.current = true;
		if (mode === 'month') {
			const first = makeDate(view.y, view.m + step, 1);
			setView({y: first.getFullYear(), m: first.getMonth()});
		} else {
			setView({y: view.y + step, m: view.m});
		}
	};

	const cellEvents = (key: string) => ({
		focusable: key === focusKey,
		buttonRef: (node: HTMLButtonElement | null) => {
			cells.current[key] = node;
		},
		onFocus: () => {
			cellFocused.current = true;
		},
		onBlur: () => {
			cellFocused.current = false;
		},
	});

	const unit = mode === 'day' ? 'month' : mode === 'month' ? 'year' : '12 years';
	const title = viewTitle(view, mode);
	const top = mode === 'year';
	const titleLabel = mode === 'day' ? 'Choose month and year' : mode === 'month' ? 'Choose year' : 'Years';

	const navButton = (dir: number) => {
		const blocked = navBlocked(view, mode, dir, bounds);
		return (
				<PanelButton
						label={`${dir < 0 ? 'Previous' : 'Next'} ${unit}`}
						disabled={blocked}
						onPress={() => setView(shiftView(view, mode, dir))}
						className="date-picker__nav"
				>
					{dir < 0 ? <ChevronLeft size={18}/> : <ChevronRight size={18}/>}
				</PanelButton>
		);
	};

	const renderDays = () => (
			<div>
				<div className="date-picker__week" aria-hidden>
					{WEEKDAYS.map((day) => <span key={day}>{day}</span>)}
				</div>
				<div className="date-picker__days">
					{dayCells(view, value, bounds, range).map((cell) => {
						const strong = cell.selected || cell.start || cell.end;
						return (
								<PanelButton
										key={cell.iso}
										{...cellEvents(cell.iso)}
										label={cell.label}
										disabled={cell.disabled}
										pressed={cell.selected}
										onPress={() => onPick(cell.date)}
										className={cx(
												'date-picker__day',
												cell.outside && 'is-outside',
												cell.today && 'is-today',
												cell.between && 'is-between',
												strong && 'is-selected',
										)}
								>
									{cell.day}
								</PanelButton>
						);
					})}
				</div>
			</div>
	);

	const renderPicks = (list: PickCell[], prefix: string, choose: (value: number) => void) => (
			<div className="date-picker__grid">
				{list.map((cell) => (
						<PanelButton
								key={cell.value}
								{...cellEvents(prefix + cell.value)}
								label={cell.label}
								disabled={cell.disabled}
								pressed={cell.selected}
								onPress={() => choose(cell.value)}
								className={cx('date-picker__pick', cell.current && 'is-today', cell.selected && 'is-selected')}
						>
							{cell.text}
						</PanelButton>
				))}
			</div>
	);

	const body = () => {
		if (mode === 'day') return renderDays();
		if (mode === 'month') {
			return renderPicks(monthCells(view.y, value, bounds), 'm', (m) => {
				setView({y: view.y, m});
				changeMode('day');
			});
		}
		return renderPicks(yearCells(view.y, value, bounds), 'y', (y) => {
			setView({y, m: view.m});
			changeMode('month');
		});
	};

	const todayAllowed = inBounds(today(), bounds);

	return (
			<div
					ref={panelRef}
					role="dialog"
					aria-label={`Choose ${label}`}
					className="date-picker__panel"
					onKeyDown={onKeyDown}
					onBlur={onLeave}
			>
				<div className="date-picker__head">
					{navButton(-1)}
					<PanelButton
							buttonRef={(node) => {
								titleRef.current = node;
							}}
							label={`${titleLabel}, ${title}`}
							onPress={() => {
								if (mode === 'day') changeMode('month');
								else if (mode === 'month') changeMode('year');
							}}
							className={cx('date-picker__title', top && 'is-top')}
					>
						{title}
						{top ? null : <ChevronDown size={16}/>}
					</PanelButton>
					{navButton(1)}
				</div>
				{body()}
				<div className="date-picker__foot">
					<PanelButton label="Today" disabled={!todayAllowed} onPress={() => onPick(today())}
					             className="date-picker__foot-btn">
						Today
					</PanelButton>
					<span className="date-picker__hint">{mode === 'day' ? toDisplay(today()) : ''}</span>
					<PanelButton label="Clear" onPress={() => onPick(null)} className="date-picker__foot-btn">
						Clear
					</PanelButton>
				</div>
			</div>
	);
}
