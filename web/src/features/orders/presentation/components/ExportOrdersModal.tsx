/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useState} from 'react';
import {Button, DatePicker, Field, Modal} from '@/core/ui';
import {shiftIso} from '@/core/ui/datePicker/calendar';
import {exportRangeDays, ORDER_EXPORT_MAX_RANGE_DAYS, type OrderExportRange} from '../../domain/OrderExport';

interface ExportOrdersModalProps {
	initialRange: OrderExportRange;
	submitting: boolean;
	onClose: () => void;
	onConfirm: (range: OrderExportRange) => void;
}

const SPAN = ORDER_EXPORT_MAX_RANGE_DAYS - 1;

export default function ExportOrdersModal({initialRange, submitting, onClose, onConfirm}: ExportOrdersModalProps) {
	const [from, setFrom] = useState(initialRange.from);
	const [to, setTo] = useState(initialRange.to);
	const invalid = !from || !to || from > to || exportRangeDays({from, to}) > ORDER_EXPORT_MAX_RANGE_DAYS;

	return (
			<Modal open onClose={() => !submitting && onClose()} title="Export orders to Excel"
			       subtitle="Orders created in this period, by the laundry's time zone." size="sm">
				<div style={{display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, alignItems: 'start'}}>
					<Field label="From" htmlFor="order-export-from">
						<DatePicker
								id="order-export-from"
								label="start date"
								value={from}
								onChange={setFrom}
								min={to ? shiftIso(to, -SPAN) : undefined}
								max={to || undefined}
								minNote={`${ORDER_EXPORT_MAX_RANGE_DAYS} days before the end date`}
								maxNote="the end date"
								rangeStart={from}
								rangeEnd={to}
								disabled={submitting}
						/>
					</Field>
					<Field label="To" htmlFor="order-export-to">
						<DatePicker
								id="order-export-to"
								label="end date"
								value={to}
								onChange={setTo}
								min={from || undefined}
								max={from ? shiftIso(from, SPAN) : undefined}
								minNote="the start date"
								maxNote={`${ORDER_EXPORT_MAX_RANGE_DAYS} days after the start date`}
								rangeStart={from}
								rangeEnd={to}
								disabled={submitting}
						/>
					</Field>
				</div>
				<p className="muted" style={{fontSize: 12, marginTop: 10}}>
					Up to {ORDER_EXPORT_MAX_RANGE_DAYS} days per export. The file is prepared in the background. You'll get
					a notification when it's ready, and it can be downloaded for 1 day.
				</p>
				<div className="row" style={{gap: 8, justifyContent: 'flex-end', marginTop: 16}}>
					<Button type="button" variant="ghost" disabled={submitting} onClick={onClose}>Cancel</Button>
					<Button type="button" disabled={submitting || invalid} onClick={() => onConfirm({from, to})}>
						{submitting ? 'Starting…' : 'Export'}
					</Button>
				</div>
			</Modal>
	);
}
