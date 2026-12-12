/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export interface OrderExportRange {
	from: string;
	to: string;
}

export type OrderExportFormat = 'xlsx' | 'csv';

export type OrderExportDelimiter = 'comma' | 'tab';

export interface OrderExportRequest extends OrderExportRange {
	format: OrderExportFormat;
	delimiter: OrderExportDelimiter;
	serviceIds: string[];
}

export const ORDER_EXPORT_FORMAT_LABELS: Record<OrderExportFormat, string> = {
	xlsx: 'Excel (.xlsx)',
	csv: 'CSV (.csv)',
};

export const ORDER_EXPORT_DELIMITER_LABELS: Record<OrderExportDelimiter, string> = {
	comma: 'Comma (,)',
	tab: 'Tab',
};

export interface OrderExportTicket {
	exportId: string;
	expiresAt: string;
}

export interface OrderExportDownload {
	url: string;
	fileName: string;
	rowCount: number;
	expiresAt: string;
}

export const ORDER_EXPORT_MAX_RANGE_DAYS = 366;

export const ORDER_EXPORT_MAX_SERVICES = 50;

const DAY_MS = 86_400_000;

export function exportRangeDays(range: OrderExportRange): number {
	return Math.round((Date.parse(`${range.to}T00:00:00Z`) - Date.parse(`${range.from}T00:00:00Z`)) / DAY_MS) + 1;
}
