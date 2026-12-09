/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useRef, useState} from 'react';
import {createPortal} from 'react-dom';
import {CalendarDays, X} from 'lucide-react';
import RangeCalendar from './dateRangePicker/RangeCalendar';
import {END_OF_DAY, formatMoment, fromIso, fromLocal, type PresetKind, START_OF_DAY, toIso, toLocal} from './dateRangePicker/calendar';

export interface DateRangeValue {
	from: string;
	to: string;
}

export interface DateRangePickerProps {
	id?: string;
	label: string;
	value: DateRangeValue;
	onChange: (value: DateRangeValue) => void;
	min?: string;
	max?: string;
	maxDays?: number;
	withTime?: boolean;
	presets?: PresetKind;
	placeholder?: string;
	disabled?: boolean;
}

export const DateRangePicker: React.FC<DateRangePickerProps> = ({
	                                                                id,
	                                                                label,
	                                                                value,
	                                                                onChange,
	                                                                min,
	                                                                max,
	                                                                maxDays,
	                                                                withTime = false,
	                                                                presets = 'past',
	                                                                placeholder = 'Pick a date range',
	                                                                disabled = false,
                                                                }) => {
	const [open, setOpen] = useState(false);
	const trigger = useRef<HTMLButtonElement>(null);
	const from = fromLocal(value.from);
	const to = fromLocal(value.to);
	const complete = !!from.date && !!to.date;
	const text = complete
			? `${formatMoment(from.date, withTime ? from.time : null)} – ${formatMoment(to.date, withTime ? to.time : null)}`
			: '';

	const close = () => {
		setOpen(false);
		trigger.current?.focus();
	};

	return (
			<div className={`range-picker${disabled ? ' range-picker--disabled' : ''}`}>
				<button
						ref={trigger}
						id={id}
						type="button"
						className="range-picker__trigger"
						disabled={disabled}
						aria-haspopup="dialog"
						aria-expanded={open}
						aria-label={text ? `${label}: ${text}` : label}
						onClick={() => setOpen(true)}
				>
					<CalendarDays size={16}/>
					<span className={text ? 'range-picker__value' : 'range-picker__placeholder'}>{text || placeholder}</span>
				</button>
				{text && !disabled ? (
						<button type="button" className="range-picker__clear" aria-label={`Clear ${label}`}
						        onClick={() => onChange({from: '', to: ''})}>
							<X size={14}/>
						</button>
				) : null}
				{open && createPortal(
						<>
							<div className="range-picker__backdrop" onClick={close}/>
							<RangeCalendar
									label={label}
									value={{start: from.date, end: complete ? to.date : null}}
									times={withTime ? {start: from.time ?? START_OF_DAY, end: to.time ?? END_OF_DAY} : null}
									bounds={{min: fromIso(min), max: fromIso(max)}}
									maxDays={maxDays ?? null}
									presets={presets}
									onApply={(range, times) => {
										onChange(times
												? {from: toLocal(range.start, times.start), to: toLocal(range.end, times.end)}
												: {from: toIso(range.start), to: toIso(range.end)});
										close();
									}}
									onClose={close}
							/>
						</>,
						document.body,
				)}
			</div>
	);
};
