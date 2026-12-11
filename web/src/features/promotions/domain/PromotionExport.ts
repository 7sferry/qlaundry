/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export interface PromotionExportRange {
	from: string;
	to: string;
}

export type PromotionExportFormat = 'xlsx' | 'csv';

export type PromotionExportDelimiter = 'comma' | 'tab';

export interface PromotionExportRequest extends PromotionExportRange {
	format: PromotionExportFormat;
	delimiter: PromotionExportDelimiter;
}

export const PROMOTION_EXPORT_FORMAT_LABELS: Record<PromotionExportFormat, string> = {
	xlsx: 'Excel (.xlsx)',
	csv: 'CSV (.csv)',
};

export const PROMOTION_EXPORT_DELIMITER_LABELS: Record<PromotionExportDelimiter, string> = {
	comma: 'Comma (,)',
	tab: 'Tab',
};

export interface PromotionExportTicket {
	exportId: string;
	expiresAt: string;
}

export interface PromotionExportDownload {
	url: string;
	fileName: string;
	rowCount: number;
	expiresAt: string;
}

export const PROMOTION_EXPORT_MAX_RANGE_DAYS = 366;

const DAY_MS = 86_400_000;

export function promotionExportRangeDays(range: PromotionExportRange): number {
	return Math.round((Date.parse(`${range.to}T00:00:00Z`) - Date.parse(`${range.from}T00:00:00Z`)) / DAY_MS) + 1;
}
