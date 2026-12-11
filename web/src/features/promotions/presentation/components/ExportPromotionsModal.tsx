/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useState} from 'react';
import {Button, DateRangePicker, type DateRangeValue, Field, Modal, Select} from '@/core/ui';
import {
	PROMOTION_EXPORT_DELIMITER_LABELS,
	PROMOTION_EXPORT_FORMAT_LABELS,
	PROMOTION_EXPORT_MAX_RANGE_DAYS,
	type PromotionExportDelimiter,
	type PromotionExportFormat,
	type PromotionExportRequest,
} from '../../domain/PromotionExport';

interface ExportPromotionsModalProps {
	submitting: boolean;
	onClose: () => void;
	onConfirm: (request: PromotionExportRequest) => void;
}

const FORMATS = Object.keys(PROMOTION_EXPORT_FORMAT_LABELS) as PromotionExportFormat[];
const DELIMITERS = Object.keys(PROMOTION_EXPORT_DELIMITER_LABELS) as PromotionExportDelimiter[];

export default function ExportPromotionsModal({submitting, onClose, onConfirm}: ExportPromotionsModalProps) {
	const [range, setRange] = useState<DateRangeValue>({from: '', to: ''});
	const [format, setFormat] = useState<PromotionExportFormat>('xlsx');
	const [delimiter, setDelimiter] = useState<PromotionExportDelimiter>('comma');
	const ready = !!range.from && !!range.to;

	return (
			<Modal open onClose={() => !submitting && onClose()} title="Export promotions"
			       subtitle="One row per promotion running in this period, with its redemptions, discount and revenue.">
				<Field label="Period" htmlFor="promotion-export-period"
				       hint={`Up to ${PROMOTION_EXPORT_MAX_RANGE_DAYS} days per export.`}>
					<DateRangePicker
							id="promotion-export-period"
							label="export period"
							value={range}
							onChange={setRange}
							maxDays={PROMOTION_EXPORT_MAX_RANGE_DAYS}
							disabled={submitting}
					/>
				</Field>
				<div className="form-grid">
					<Field label="Format" htmlFor="promotion-export-format">
						<Select
								id="promotion-export-format"
								value={format}
								disabled={submitting}
								onChange={(e) => setFormat(e.target.value as PromotionExportFormat)}
						>
							{FORMATS.map((value) => (
									<option key={value} value={value}>{PROMOTION_EXPORT_FORMAT_LABELS[value]}</option>
							))}
						</Select>
					</Field>
					{format === 'csv' && (
							<Field label="Separator" htmlFor="promotion-export-delimiter">
								<Select
										id="promotion-export-delimiter"
										value={delimiter}
										disabled={submitting}
										onChange={(e) => setDelimiter(e.target.value as PromotionExportDelimiter)}
								>
									{DELIMITERS.map((value) => (
											<option key={value} value={value}>{PROMOTION_EXPORT_DELIMITER_LABELS[value]}</option>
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
					        onClick={() => onConfirm({...range, format, delimiter})}>
						{submitting ? 'Starting…' : 'Export'}
					</Button>
				</div>
			</Modal>
	);
}
