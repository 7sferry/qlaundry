/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export type NotificationType =
	| 'order_staff_assigned'
	| 'order_export_ready'
	| 'order_export_failed'
	| 'promotion_export_ready'
	| 'promotion_export_failed';

export interface StaffNotification {
	id: string;
	type: NotificationType;
	referenceId: string;
	referenceNumber: string;
	actorName: string | null;
	selfAssigned: boolean;
	read: boolean;
	createdAt: string;
}

export const NOTIFICATION_PAGE_SIZE = 10;
