/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useEffect, useRef, useState} from 'react';
import {Check, ChevronDown, X} from 'lucide-react';

export interface MultiSelectOption {
	value: string;
	label: string;
}

export interface MultiSelectProps {
	id?: string;
	label: string;
	options: MultiSelectOption[];
	value: string[];
	onChange: (value: string[]) => void;
	placeholder: string;
	summary: (count: number) => string;
	max?: number;
	loading?: boolean;
	emptyText?: string;
	disabled?: boolean;
}

export const MultiSelect: React.FC<MultiSelectProps> = ({
	                                                        id,
	                                                        label,
	                                                        options,
	                                                        value,
	                                                        onChange,
	                                                        placeholder,
	                                                        summary,
	                                                        max,
	                                                        loading = false,
	                                                        emptyText = 'Nothing to choose from.',
	                                                        disabled = false,
                                                        }) => {
	const [open, setOpen] = useState(false);
	const root = useRef<HTMLDivElement>(null);
	const selected = new Set(value);
	const full = max !== undefined && value.length >= max;
	const text = value.length === 0
			? ''
			: value.length === 1
					? options.find((option) => option.value === value[0])?.label ?? summary(1)
					: summary(value.length);

	useEffect(() => {
		if (!open) return;
		const handler = (e: MouseEvent) => {
			if (root.current && !root.current.contains(e.target as Node)) setOpen(false);
		};
		document.addEventListener('mousedown', handler);
		return () => document.removeEventListener('mousedown', handler);
	}, [open]);

	const toggle = (option: string) => {
		onChange(selected.has(option) ? value.filter((v) => v !== option) : [...value, option]);
	};

	const onKeyDown = (e: React.KeyboardEvent<HTMLDivElement>) => {
		if (e.key === 'Escape' && open) {
			e.preventDefault();
			e.stopPropagation();
			setOpen(false);
		}
	};

	return (
			<div ref={root} className="multi-select" onKeyDown={onKeyDown}>
				<div className="multi-select__control">
					<button
							id={id}
							type="button"
							className="multi-select__trigger"
							disabled={disabled}
							aria-haspopup="listbox"
							aria-expanded={open}
							aria-label={text ? `${label}: ${text}` : label}
							onClick={() => setOpen((prev) => !prev)}
					>
						<span className={text ? 'multi-select__value' : 'multi-select__placeholder'}>{text || placeholder}</span>
						<ChevronDown size={16} className="multi-select__chevron"/>
					</button>
					{value.length > 0 && !disabled ? (
							<button type="button" className="multi-select__clear" aria-label={`Clear ${label}`}
							        onClick={() => onChange([])}>
								<X size={14}/>
							</button>
					) : null}
				</div>
				{open && (
						<div className="multi-select__panel" role="listbox" aria-multiselectable aria-label={label}>
							{loading ? (
									<p className="multi-select__empty">Loading…</p>
							) : options.length === 0 ? (
									<p className="multi-select__empty">{emptyText}</p>
							) : (
									options.map((option) => {
										const checked = selected.has(option.value);
										const blocked = !checked && full;
										return (
												<label key={option.value}
												       className={`multi-select__option${checked ? ' multi-select__option--checked' : ''}${blocked ? ' multi-select__option--disabled' : ''}`}
												       role="option" aria-selected={checked}>
													<input type="checkbox" checked={checked} disabled={blocked || disabled}
													       onChange={() => toggle(option.value)}/>
													<span className="multi-select__box">{checked && <Check size={12}/>}</span>
													<span>{option.label}</span>
												</label>
										);
									})
							)}
							{max !== undefined && full && (
									<p className="multi-select__empty">Up to {max} can be chosen.</p>
							)}
						</div>
				)}
			</div>
	);
};
