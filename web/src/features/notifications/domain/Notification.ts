/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export type NotificationType = 'order_staff_assigned';

export interface StaffNotification {
	id: string;
	type: NotificationType;
	orderId: string;
	orderNumber: string;
	actorName: string | null;
	selfAssigned: boolean;
	read: boolean;
	createdAt: string;
}

export const NOTIFICATION_PAGE_SIZE = 10;
