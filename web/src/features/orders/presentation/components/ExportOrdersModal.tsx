/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useState} from 'react';
import {Button, DateRangePicker, type DateRangeValue, Field, Modal, MultiSelect, Select} from '@/core/ui';
import {
	ORDER_EXPORT_DELIMITER_LABELS,
	ORDER_EXPORT_FORMAT_LABELS,
	ORDER_EXPORT_MAX_RANGE_DAYS,
	ORDER_EXPORT_MAX_SERVICES,
	type OrderExportDelimiter,
	type OrderExportFormat,
	type OrderExportRequest,
} from '../../domain/OrderExport';
import {useServices} from '../useOrders';

interface ExportOrdersModalProps {
	submitting: boolean;
	onClose: () => void;
	onConfirm: (request: OrderExportRequest) => void;
}

const FORMATS = Object.keys(ORDER_EXPORT_FORMAT_LABELS) as OrderExportFormat[];
const DELIMITERS = Object.keys(ORDER_EXPORT_DELIMITER_LABELS) as OrderExportDelimiter[];

export default function ExportOrdersModal({submitting, onClose, onConfirm}: ExportOrdersModalProps) {
	const [range, setRange] = useState<DateRangeValue>({from: '', to: ''});
	const [format, setFormat] = useState<OrderExportFormat>('xlsx');
	const [delimiter, setDelimiter] = useState<OrderExportDelimiter>('comma');
	const [serviceIds, setServiceIds] = useState<string[]>([]);
	const {services, loading: servicesLoading} = useServices();
	const serviceOptions = services.map((service) => ({value: service.id, label: service.name}));
	const ready = !!range.from && !!range.to;

	return (
			<Modal open onClose={() => !submitting && onClose()} title="Export orders"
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
				<Field label="Services" htmlFor="order-export-services"
				       hint={`Leave empty for all services. Up to ${ORDER_EXPORT_MAX_SERVICES}.`}>
					<MultiSelect
							id="order-export-services"
							label="services"
							options={serviceOptions}
							value={serviceIds}
							onChange={setServiceIds}
							placeholder="All services"
							summary={(count) => `${count} services`}
							max={ORDER_EXPORT_MAX_SERVICES}
							loading={servicesLoading}
							emptyText="No active services."
							disabled={submitting}
					/>
				</Field>
				<div className="form-grid">
					<Field label="Format" htmlFor="order-export-format">
						<Select
								id="order-export-format"
								value={format}
								disabled={submitting}
								onChange={(e) => setFormat(e.target.value as OrderExportFormat)}
						>
							{FORMATS.map((value) => (
									<option key={value} value={value}>{ORDER_EXPORT_FORMAT_LABELS[value]}</option>
							))}
						</Select>
					</Field>
					{format === 'csv' && (
							<Field label="Separator" htmlFor="order-export-delimiter">
								<Select
										id="order-export-delimiter"
										value={delimiter}
										disabled={submitting}
										onChange={(e) => setDelimiter(e.target.value as OrderExportDelimiter)}
								>
									{DELIMITERS.map((value) => (
											<option key={value} value={value}>{ORDER_EXPORT_DELIMITER_LABELS[value]}</option>
									))}
								</Select>
							</Field>
					)}
				</div>
				<p className="muted" style={{fontSize: 12, marginTop: 4}}>
					The file is prepared in the background. You'll get a notification when it's ready, and it can be
					downloaded for 1 day.
				</p>
				<div className="row" style={{gap: 8, justifyContent: 'flex-end', marginTop: 16}}>
					<Button type="button" variant="ghost" disabled={submitting} onClick={onClose}>Cancel</Button>
					<Button type="button" disabled={submitting || !ready}
					        onClick={() => onConfirm({...range, format, delimiter, serviceIds})}>
						{submitting ? 'Starting…' : 'Export'}
					</Button>
				</div>
			</Modal>
	);
}
