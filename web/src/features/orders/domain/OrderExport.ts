/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export interface OrderExportRange {
	from: string;
	to: string;
}

export interface OrderExportTicket {
	exportId: string;
	expiresAt: string;
}

export interface OrderExportDownload {
	url: string;
	fileName: string;
	rowCount: number;
	truncated: boolean;
	expiresAt: string;
}

export const ORDER_EXPORT_MAX_ROWS = 1_048_575;

export const ORDER_EXPORT_MAX_RANGE_DAYS = 366;

const DAY_MS = 86_400_000;

export function exportRangeDays(range: OrderExportRange): number {
	return Math.round((Date.parse(`${range.to}T00:00:00Z`) - Date.parse(`${range.from}T00:00:00Z`)) / DAY_MS) + 1;
}
