/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {
	NotificationListParams,
	NotificationRepository,
	NotificationStreamHandlers,
} from '../domain/NotificationRepository';

export const notificationUseCases = (repository: NotificationRepository) => ({
	listNotifications: (params?: NotificationListParams) => repository.getNotifications(params),
	getUnreadCount: () => repository.getUnreadCount(),
	markRead: (notificationId: string): Promise<void> => {
		if (!notificationId.trim()) return Promise.reject(new Error('Notification id is required.'));
		return repository.markRead(notificationId);
	},
	markAllRead: () => repository.markAllRead(),
	subscribe: (handlers: NotificationStreamHandlers, signal: AbortSignal) => repository.subscribe(handlers, signal),
});
