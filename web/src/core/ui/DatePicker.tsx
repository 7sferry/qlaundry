/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useEffect, useRef, useState} from 'react';
import {createPortal} from 'react-dom';
import {CalendarDays, X} from 'lucide-react';
import CalendarPanel from './datePicker/CalendarPanel';
import {
	type Bounds,
	type Box,
	boundsMessage,
	fromIso,
	inBounds,
	maskInput,
	MESSAGES,
	outOfView,
	parseDisplay,
	parseLoose,
	type Range,
	readTyped,
	toDisplay,
	toIso,
} from './datePicker/calendar';

export interface DatePickerProps {
	id?: string;
	label: string;
	value: string;
	onChange: (value: string) => void;
	min?: string;
	max?: string;
	minNote?: string;
	maxNote?: string;
	rangeStart?: string;
	rangeEnd?: string;
	placeholder?: string;
	disabled?: boolean;
}

const scrollParent = (node: HTMLElement | null): HTMLElement | null => {
	let current = node?.parentElement ?? null;
	while (current) {
		const {overflowY} = window.getComputedStyle(current);
		if ((overflowY === 'auto' || overflowY === 'scroll') && current.scrollHeight > current.clientHeight) return current;
		current = current.parentElement;
	}
	return (document.scrollingElement as HTMLElement | null) ?? null;
};

const isInside = (node: HTMLElement | null, target: EventTarget | null): boolean =>
		!!node && target instanceof Node && node.contains(target);

export const DatePicker: React.FC<DatePickerProps> = ({
	                                                      id,
	                                                      label,
	                                                      value: iso,
	                                                      onChange,
	                                                      min,
	                                                      max,
	                                                      minNote,
	                                                      maxNote,
	                                                      rangeStart,
	                                                      rangeEnd,
	                                                      placeholder = 'DD/MM/YYYY',
	                                                      disabled = false,
                                                      }) => {
	const value = fromIso(iso);
	const bounds: Bounds = {min: fromIso(min), max: fromIso(max)};
	const range: Range = [fromIso(rangeStart), fromIso(rangeEnd)];
	const notes = {min: minNote, max: maxNote};

	const [text, setText] = useState(toDisplay(value));
	const [syncedIso, setSyncedIso] = useState(iso);
	const [message, setMessage] = useState('');
	const [open, setOpen] = useState(false);
	const [focusRequest, setFocusRequest] = useState(0);
	const [jumpTo, setJumpTo] = useState('');
	const anchor = useRef<HTMLDivElement>(null);
	const panel = useRef<HTMLDivElement>(null);
	const backdrop = useRef<HTMLDivElement>(null);
	const input = useRef<HTMLInputElement>(null);
	const textRef = useRef(text);
	const quietFocus = useRef(false);

	if (syncedIso !== iso) {
		setSyncedIso(iso);
		if (toIso(parseDisplay(text)) !== iso) setText(toDisplay(value));
	}

	useEffect(() => {
		textRef.current = text;
	}, [text]);

	const checkPartial = () => {
		const current = textRef.current;
		if (current && current.length < 10) setMessage(MESSAGES.partial);
	};

	const focusInput = () => {
		quietFocus.current = true;
		input.current?.focus();
	};

	const show = (grid: boolean) => {
		if (disabled) return;
		setJumpTo('');
		setFocusRequest((n) => (grid ? n + 1 : 0));
		setOpen(true);
	};

	const hide = (returnFocus: boolean) => {
		setOpen(false);
		if (returnFocus) focusInput();
		else checkPartial();
	};

	const leaveSoon = () => {
		setTimeout(() => {
			const active = document.activeElement;
			if (isInside(anchor.current, active) || isInside(panel.current, active)) return;
			setOpen(false);
			checkPartial();
		}, 0);
	};

	useEffect(() => {
		if (!open) return undefined;
		const close = () => {
			setOpen(false);
			const current = textRef.current;
			if (current && current.length < 10) setMessage(MESSAGES.partial);
		};
		const onPointer = (e: PointerEvent) => {
			if (isInside(anchor.current, e.target) || isInside(panel.current, e.target)) return;
			close();
		};
		const onScroll = (e: Event) => {
			if (isInside(panel.current, e.target)) return;
			const rect = anchor.current?.getBoundingClientRect();
			if (!rect) return;
			const box: Box = {x: rect.left, y: rect.top, width: rect.width, height: rect.height};
			if (outOfView(box, {width: window.innerWidth, height: window.innerHeight})) close();
		};
		const onWheel = (e: WheelEvent) => {
			const inPanel = isInside(panel.current, e.target);
			if (!inPanel && !isInside(backdrop.current, e.target)) return;
			const own = panel.current;
			if (inPanel && own && own.scrollHeight > own.clientHeight) return;
			scrollParent(anchor.current)?.scrollBy({left: e.deltaX, top: e.deltaY});
		};
		document.addEventListener('pointerdown', onPointer, true);
		document.addEventListener('wheel', onWheel, {passive: true});
		window.addEventListener('scroll', onScroll, true);
		return () => {
			document.removeEventListener('pointerdown', onPointer, true);
			document.removeEventListener('wheel', onWheel);
			window.removeEventListener('scroll', onScroll, true);
		};
	}, [open]);

	const commit = (date: Date | null) => {
		const next = toIso(date);
		setText(toDisplay(date));
		setMessage('');
		if (next !== iso) onChange(next);
	};

	const onTextChange = (next: string) => {
		const pasted = next.length - text.length > 1 ? parseLoose(next) : null;
		const masked = pasted ? toDisplay(pasted) : maskInput(text, next);
		setText(masked);
		const typed = readTyped(masked, bounds);
		if (typed.kind === 'empty') {
			setMessage('');
			if (value) commit(null);
			return;
		}
		if (typed.kind === 'partial') {
			setMessage('');
			return;
		}
		if (typed.kind === 'invalid') {
			setMessage(MESSAGES.invalid);
			return;
		}
		if (open && typed.date) setJumpTo(toIso(typed.date));
		if (typed.kind === 'outside') {
			setMessage(boundsMessage(bounds, notes));
			return;
		}
		commit(typed.date);
	};

	const onKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
		if (e.key === 'ArrowDown') {
			e.preventDefault();
			show(true);
		} else if (e.key === 'Escape' && open) {
			e.preventDefault();
			e.stopPropagation();
			hide(false);
		} else if (e.key === 'Enter') {
			setOpen(false);
			checkPartial();
		}
	};

	const shownMessage = message || (value && !inBounds(value, bounds) ? boundsMessage(bounds, notes) : '');

	return (
			<div className="date-picker">
				<div
						ref={anchor}
						className={[
							'date-picker__field',
							shownMessage && 'date-picker__field--error',
							disabled && 'date-picker__field--disabled',
						].filter(Boolean).join(' ')}
				>
					<input
							ref={input}
							id={id}
							className="date-picker__input"
							value={text}
							onChange={(e) => onTextChange(e.target.value)}
							onKeyDown={onKeyDown}
							onFocus={() => {
								if (quietFocus.current) {
									quietFocus.current = false;
									return;
								}
								show(false);
							}}
							onBlur={leaveSoon}
							disabled={disabled}
							placeholder={placeholder}
							inputMode="numeric"
							maxLength={10}
							aria-label={label}
							aria-invalid={!!shownMessage || undefined}
					/>
					{text && !disabled ? (
							<button
									type="button"
									className="date-picker__clear"
									aria-label={`Clear ${label}`}
									onClick={() => {
										commit(null);
										focusInput();
									}}
							>
								<X size={14}/>
							</button>
					) : null}
					<button
							type="button"
							className="date-picker__toggle"
							aria-label={`Open calendar for ${label}`}
							aria-expanded={open}
							disabled={disabled}
							onClick={() => (open ? hide(true) : show(true))}
					>
						<CalendarDays size={16}/>
					</button>
				</div>
				{shownMessage ? <span className="field__error" aria-live="polite">{shownMessage}</span> : null}
				{open && createPortal(
						<>
							<div ref={backdrop} className="date-picker__backdrop"/>
							<CalendarPanel
									label={label}
									value={value}
									bounds={bounds}
									range={range}
									jumpTo={jumpTo}
									focusRequest={focusRequest}
									panelRef={panel}
									onPick={(date) => {
										commit(date);
										hide(true);
									}}
									onClose={() => hide(true)}
									onLeave={leaveSoon}
							/>
						</>,
						document.body,
				)}
			</div>
	);
};
