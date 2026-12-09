/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {Time} from './calendar';

interface TimeSelectProps {
	label: string;
	value: Time;
	onChange: (time: Time) => void;
}

const pad = (n: number) => String(n).padStart(2, '0');
const HOURS = Array.from({length: 24}, (_, i) => i);
const MINUTES = Array.from({length: 60}, (_, i) => i);

export default function TimeSelect({label, value, onChange}: TimeSelectProps) {
	return (
			<div className="range-picker__time" role="group" aria-label={`${label} time`}>
				<span className="range-picker__time-label">{label}</span>
				<select className="select range-picker__time-select" aria-label={`${label} hour`} value={value.hour}
				        onChange={(e) => onChange({hour: Number(e.target.value), minute: value.minute})}>
					{HOURS.map((h) => <option key={h} value={h}>{pad(h)}</option>)}
				</select>
				<span aria-hidden>:</span>
				<select className="select range-picker__time-select" aria-label={`${label} minute`} value={value.minute}
				        onChange={(e) => onChange({hour: value.hour, minute: Number(e.target.value)})}>
					{MINUTES.map((m) => <option key={m} value={m}>{pad(m)}</option>)}
				</select>
			</div>
	);
}
