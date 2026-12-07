/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {Page} from '@/core/pagination/Pagination';
import type {StaffNotification} from './Notification';

export interface NotificationListParams {
	after?: string;
	pageSize?: number;
}

export interface NotificationStreamHandlers {
	onOpen: () => void;
	onNotification: (notification: StaffNotification) => void;
	onEvicted: () => void;
}

export interface NotificationRepository {
	getNotifications(params?: NotificationListParams): Promise<Page<StaffNotification>>;

	getUnreadCount(): Promise<number>;

	markRead(notificationId: string): Promise<void>;

	markAllRead(): Promise<void>;

	subscribe(handlers: NotificationStreamHandlers, signal: AbortSignal): Promise<void>;
}
