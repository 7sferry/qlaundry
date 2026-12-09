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
	cx,
	type DateRange,
	DAY_MODE,
	END_OF_DAY,
	formatMoment,
	type FullRange,
	type PaneState,
	pickDate,
	presetAllowed,
	type PresetKind,
	presetRanges,
	rangeDays,
	sameDay,
	shiftMonth,
	START_OF_DAY,
	type Time,
	today,
	viewFor,
} from './calendar';

export type RangeTimes = { start: Time; end: Time };

export interface RangeCalendarProps {
	label: string;
	value: DateRange;
	times: RangeTimes | null;
	bounds: Bounds;
	maxDays: number | null;
	presets: PresetKind;
	onApply: (range: FullRange, times: RangeTimes | null) => void;
	onClose: () => void;
}

const sameMonth = (date: Date, view: CalendarView) => date.getFullYear() === view.y && date.getMonth() === view.m;

export default function RangeCalendar({label, value, times, bounds, maxDays, presets, onApply, onClose}: RangeCalendarProps) {
	const now = today();
	const withTime = times !== null;
	const [draft, setDraft] = useState<DateRange>(value);
	const [startTime, setStartTime] = useState<Time>(times?.start ?? START_OF_DAY);
	const [endTime, setEndTime] = useState<Time>(times?.end ?? END_OF_DAY);
	const [hover, setHover] = useState<Date | null>(null);
	const [view, setView] = useState<CalendarView>(() => {
		if (value.start && value.end) return viewFor({start: value.start, end: value.end});
		const anchor = clampDate(now, bounds);
		return {y: anchor.getFullYear(), m: anchor.getMonth()};
	});
	const [panes, setPanes] = useState<[PaneState, PaneState]>([DAY_MODE, DAY_MODE]);

	const right = shiftMonth(view, 1);
	const roving = useRovingDay(value.start ?? clampDate(now, bounds), view, 2,
			(date) => (panes[0].mode === 'day' && sameMonth(date, view)) || (panes[1].mode === 'day' && sameMonth(date, right)),
			setView);

	const setPane = (index: 0 | 1, state: PaneState) => {
		setPanes((current) => (index === 0 ? [state, current[1]] : [current[0], state]));
	};

	const showMonth = (index: 0 | 1, y: number, m: number) => {
		setView(index === 0 ? {y, m} : shiftMonth({y, m}, -1));
		setPane(index, DAY_MODE);
	};

	const pick = (date: Date) => {
		setDraft((current) => pickDate(current, date));
		roving.setFocus(date);
		setHover(null);
	};

	const onKeyDown = (e: React.KeyboardEvent<HTMLDivElement>) => {
		if (e.key === 'Escape') {
			e.preventDefault();
			e.stopPropagation();
			onClose();
			return;
		}
		const next = roving.move(e);
		if (!next) return;
		setPanes([DAY_MODE, DAY_MODE]);
		if (draft.start && !draft.end) setHover(next);
	};

	const complete = draft.start && draft.end ? {start: draft.start, end: draft.end} : null;
	const timeError = !!complete && withTime && compareMoments(complete.end, endTime, complete.start, startTime) <= 0
			? 'The end must be after the start.' : '';
	const choosePreset = (range: FullRange) => {
		if (!withTime) {
			onApply(range, null);
			return;
		}
		setDraft(range);
		setView(viewFor(range));
		setPanes([DAY_MODE, DAY_MODE]);
	};

	const summary = () => {
		if (timeError) return timeError;
		if (complete) {
			const days = rangeDays(complete.start, complete.end);
			return `${formatMoment(complete.start, withTime ? startTime : null)} – ${formatMoment(complete.end, withTime ? endTime : null)}`
					+ ` · ${days} ${days === 1 ? 'day' : 'days'}`;
		}
		if (draft.start) {
			return `${formatMoment(draft.start, withTime ? startTime : null)} – … Pick the end date${maxDays ? ` (up to ${maxDays} days)` : ''}.`;
		}
		return 'Pick the start date.';
	};

	const paneProps = {
		draft,
		hover,
		bounds,
		maxDays,
		focusIso: roving.focusIso,
		onShift: (dir: number) => setView(shiftMonth(view, dir)),
		onPick: pick,
		onHover: (date: Date | null) => setHover(draft.start && !draft.end ? date : null),
		onFocusDay: roving.onFocusDay,
		registerCell: roving.registerCell,
	};

	const presetList = presetRanges(now, presets);
	const canApply = !!complete && !timeError;

	return (
			<div role="dialog" aria-label={`Choose ${label}`} tabIndex={-1} className="range-picker__panel" onKeyDown={onKeyDown}>
				<div className="range-picker__main">
					{presetList.length > 0 && (
							<div className="range-picker__presets" role="group" aria-label="Quick ranges">
								{presetList.map((preset) => {
									const allowed = presetAllowed(preset, bounds, maxDays);
									const active = !!complete && sameDay(complete.start, preset.start) && sameDay(complete.end, preset.end);
									return (
											<button
													key={preset.label}
													type="button"
													className={cx('range-picker__preset', active && 'is-active', !allowed && 'is-disabled')}
													aria-disabled={!allowed || undefined}
													aria-pressed={active}
													onClick={() => allowed && choosePreset({start: preset.start, end: preset.end})}
											>
												{preset.label}
											</button>
									);
								})}
							</div>
					)}
					<div className="range-picker__panes">
						<CalendarPane {...paneProps} side="left" view={view} state={panes[0]}
						              onState={(state) => setPane(0, state)} onMonth={(y, m) => showMonth(0, y, m)}/>
						<CalendarPane {...paneProps} side="right" view={right} state={panes[1]}
						              onState={(state) => setPane(1, state)} onMonth={(y, m) => showMonth(1, y, m)}/>
					</div>
				</div>
				{withTime && (
						<div className="range-picker__times">
							<TimeSelect label="Start" value={startTime} onChange={setStartTime}/>
							<TimeSelect label="End" value={endTime} onChange={setEndTime}/>
						</div>
				)}
				<div className="range-picker__foot">
					<span className={cx('range-picker__summary', timeError && 'is-error')} aria-live="polite">{summary()}</span>
					<div className="range-picker__actions">
						<button type="button" className="range-picker__action" onClick={() => {
							setDraft({start: null, end: null});
							setHover(null);
						}}>
							Clear
						</button>
						<button type="button" className="range-picker__action" onClick={onClose}>Cancel</button>
						<button
								type="button"
								className={cx('range-picker__action range-picker__action--primary', !canApply && 'is-disabled')}
								aria-disabled={!canApply || undefined}
								onClick={() => canApply && complete && onApply(complete, withTime ? {start: startTime, end: endTime} : null)}
						>
							Apply
						</button>
					</div>
				</div>
			</div>
	);
}
