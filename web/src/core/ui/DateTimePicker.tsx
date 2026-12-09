/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useRef, useState} from 'react';
import {createPortal} from 'react-dom';
import {CalendarClock, X} from 'lucide-react';
import DateTimeCalendar from './dateRangePicker/DateTimeCalendar';
import {formatMoment, fromLocal, toLocal} from './dateRangePicker/calendar';

export interface DateTimePickerProps {
	id?: string;
	label: string;
	value: string;
	onChange: (value: string) => void;
	min?: string;
	max?: string;
	clearable?: boolean;
	placeholder?: string;
	disabled?: boolean;
}

export const DateTimePicker: React.FC<DateTimePickerProps> = ({
	                                                              id,
	                                                              label,
	                                                              value,
	                                                              onChange,
	                                                              min,
	                                                              max,
	                                                              clearable = true,
	                                                              placeholder = 'Pick a date and time',
	                                                              disabled = false,
                                                              }) => {
	const [open, setOpen] = useState(false);
	const trigger = useRef<HTMLButtonElement>(null);
	const moment = fromLocal(value);
	const text = formatMoment(moment.date, moment.time);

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
					<CalendarClock size={16}/>
					<span className={text ? 'range-picker__value' : 'range-picker__placeholder'}>{text || placeholder}</span>
				</button>
				{text && clearable && !disabled ? (
						<button type="button" className="range-picker__clear" aria-label={`Clear ${label}`} onClick={() => onChange('')}>
							<X size={14}/>
						</button>
				) : null}
				{open && createPortal(
						<>
							<div className="range-picker__backdrop" onClick={close}/>
							<DateTimeCalendar
									label={label}
									value={moment}
									min={fromLocal(min)}
									max={fromLocal(max)}
									clearable={clearable}
									onApply={(date, time) => {
										onChange(toLocal(date, time));
										close();
									}}
									onClear={() => {
										onChange('');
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
