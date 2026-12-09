/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useState} from 'react';
import CalendarPane from './CalendarPane';
import TimeSelect from './TimeSelect';
import {useRovingDay} from './useRovingDay';
import {
	type Bounds,
	type CalendarView,
	clampDate,
	compareMoments,
	currentTime,
	cx,
	DAY_MODE,
	formatMoment,
	inBounds,
	type Moment,
	type PaneState,
	shiftMonth,
	type Time,
	today,
} from './calendar';

export interface DateTimeCalendarProps {
	label: string;
	value: Moment;
	min: Moment;
	max: Moment;
	clearable: boolean;
	onApply: (date: Date, time: Time) => void;
	onClear: () => void;
	onClose: () => void;
}

const DEFAULT_TIME: Time = {hour: 9, minute: 0};

function limitMessage(date: Date, time: Time, min: Moment, max: Moment): string {
	if (min.date && compareMoments(date, time, min.date, min.time ?? {hour: 0, minute: 0}) < 0) {
		return `Must be on or after ${formatMoment(min.date, min.time)}.`;
	}
	if (max.date && compareMoments(date, time, max.date, max.time ?? {hour: 23, minute: 59}) > 0) {
		return `Must be on or before ${formatMoment(max.date, max.time)}.`;
	}
	return '';
}

export default function DateTimeCalendar({label, value, min, max, clearable, onApply, onClear, onClose}: DateTimeCalendarProps) {
	const now = today();
	const bounds: Bounds = {min: min.date, max: max.date};
	const [date, setDate] = useState<Date | null>(value.date);
	const [time, setTime] = useState<Time>(value.time ?? DEFAULT_TIME);
	const [view, setView] = useState<CalendarView>(() => {
		const anchor = value.date ?? clampDate(now, bounds);
		return {y: anchor.getFullYear(), m: anchor.getMonth()};
	});
	const [pane, setPane] = useState<PaneState>(DAY_MODE);
	const roving = useRovingDay(value.date ?? clampDate(now, bounds), view, 1,
			(day) => pane.mode === 'day' && day.getFullYear() === view.y && day.getMonth() === view.m, setView);

	const onKeyDown = (e: React.KeyboardEvent<HTMLDivElement>) => {
		if (e.key === 'Escape') {
			e.preventDefault();
			e.stopPropagation();
			onClose();
			return;
		}
		if (roving.move(e)) setPane(DAY_MODE);
	};

	const pick = (day: Date) => {
		setDate(day);
		roving.setFocus(day);
	};

	const pickNow = () => {
		pick(now);
		setView({y: now.getFullYear(), m: now.getMonth()});
		setPane(DAY_MODE);
		setTime(currentTime());
	};

	const error = date ? limitMessage(date, time, min, max) : '';
	const canApply = !!date && !error;

	return (
			<div role="dialog" aria-label={`Choose ${label}`} tabIndex={-1} className="range-picker__panel range-picker__panel--single"
			     onKeyDown={onKeyDown}>
				<div className="range-picker__panes">
					<CalendarPane
							side="single"
							view={view}
							state={pane}
							draft={{start: date, end: date}}
							hover={null}
							bounds={bounds}
							maxDays={null}
							focusIso={roving.focusIso}
							onState={setPane}
							onShift={(dir) => setView(shiftMonth(view, dir))}
							onMonth={(y, m) => {
								setView({y, m});
								setPane(DAY_MODE);
							}}
							onPick={pick}
							onHover={() => undefined}
							onFocusDay={roving.onFocusDay}
							registerCell={roving.registerCell}
					/>
				</div>
				<div className="range-picker__times">
					<TimeSelect label="Time" value={time} onChange={setTime}/>
					<button type="button" className={cx('range-picker__action', !inBounds(now, bounds) && 'is-disabled')}
					        aria-disabled={!inBounds(now, bounds) || undefined}
					        onClick={() => inBounds(now, bounds) && pickNow()}>
						Now
					</button>
				</div>
				<div className="range-picker__foot">
					<span className={cx('range-picker__summary', error && 'is-error')} aria-live="polite">
						{error || (date ? formatMoment(date, time) : 'Pick a date.')}
					</span>
					<div className="range-picker__actions">
						{clearable && <button type="button" className="range-picker__action" onClick={onClear}>Clear</button>}
						<button type="button" className="range-picker__action" onClick={onClose}>Cancel</button>
						<button
								type="button"
								className={cx('range-picker__action range-picker__action--primary', !canApply && 'is-disabled')}
								aria-disabled={!canApply || undefined}
								onClick={() => canApply && date && onApply(date, time)}
						>
							Apply
						</button>
					</div>
				</div>
			</div>
	);
}
