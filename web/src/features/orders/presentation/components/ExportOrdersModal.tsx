/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useState} from 'react';
import {Button, DateRangePicker, type DateRangeValue, Field, Modal} from '@/core/ui';
import {ORDER_EXPORT_MAX_RANGE_DAYS, type OrderExportRange} from '../../domain/OrderExport';

interface ExportOrdersModalProps {
	submitting: boolean;
	onClose: () => void;
	onConfirm: (range: OrderExportRange) => void;
}

export default function ExportOrdersModal({submitting, onClose, onConfirm}: ExportOrdersModalProps) {
	const [range, setRange] = useState<DateRangeValue>({from: '', to: ''});
	const ready = !!range.from && !!range.to;

	return (
			<Modal open onClose={() => !submitting && onClose()} title="Export orders to Excel"
			       subtitle="Orders created in this period, by the laundry's time zone.">
				<Field label="Period" htmlFor="order-export-period"
				       hint={`Up to ${ORDER_EXPORT_MAX_RANGE_DAYS} days per export.`}>
					<DateRangePicker
							id="order-export-period"
							label="export period"
							value={range}
							onChange={setRange}
							maxDays={ORDER_EXPORT_MAX_RANGE_DAYS}
							disabled={submitting}
					/>
				</Field>
				<p className="muted" style={{fontSize: 12, marginTop: 4}}>
					The file is prepared in the background. You'll get a notification when it's ready, and it can be
					downloaded for 1 day.
				</p>
				<div className="row" style={{gap: 8, justifyContent: 'flex-end', marginTop: 16}}>
					<Button type="button" variant="ghost" disabled={submitting} onClick={onClose}>Cancel</Button>
					<Button type="button" disabled={submitting || !ready} onClick={() => onConfirm(range)}>
						{submitting ? 'Starting…' : 'Export'}
					</Button>
				</div>
			</Modal>
	);
}
