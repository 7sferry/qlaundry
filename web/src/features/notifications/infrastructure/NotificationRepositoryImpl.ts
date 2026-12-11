/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {httpClient} from '@/core/http/httpClient';
import {openEventStream} from '@/core/http/eventStream';
import type {Page} from '@/core/pagination/Pagination';
import type {
	NotificationListParams,
	NotificationRepository,
	NotificationStreamHandlers,
} from '../domain/NotificationRepository';
import type {NotificationType, StaffNotification} from '../domain/Notification';
import {NOTIFICATION_ENDPOINTS} from './notificationEndpoints';

interface NotificationApiItem {
	notificationId: string;
	type: string;
	referenceId: string;
	referenceNumber: string;
	actorName: string | null;
	selfAssigned: boolean;
	read: boolean;
	createdAt: number;
}

interface NotificationListApiResponse {
	notifications: NotificationApiItem[];
	nextCursor: string | null;
	prevCursor: string | null;
}

interface UnreadCountApiResponse {
	count: number;
}

const NOTIFICATION_TYPE_FROM_WIRE: Record<string, NotificationType> = {
	ORDER_STAFF_ASSIGNED: 'order_staff_assigned',
	ORDER_EXPORT_READY: 'order_export_ready',
	ORDER_EXPORT_FAILED: 'order_export_failed',
	PROMOTION_EXPORT_READY: 'promotion_export_ready',
	PROMOTION_EXPORT_FAILED: 'promotion_export_failed',
};

const NOTIFICATION_STREAM_EVENT = 'notification';
const EVICTED_STREAM_EVENT = 'evicted';

function toStaffNotification(item: NotificationApiItem): StaffNotification | null {
	const type = NOTIFICATION_TYPE_FROM_WIRE[item.type];
	if (!type) return null;
	return {
		id: item.notificationId,
		type,
		referenceId: item.referenceId,
		referenceNumber: item.referenceNumber,
		actorName: item.actorName ?? null,
		selfAssigned: item.selfAssigned,
		read: item.read,
		createdAt: new Date(item.createdAt).toISOString(),
	};
}

function buildListQuery(params?: NotificationListParams): string {
	const query = new URLSearchParams();
	if (params?.after) query.set('after', params.after);
	if (params?.pageSize) query.set('pageSize', String(params.pageSize));
	const text = query.toString();
	return text ? `?${text}` : '';
}

export class NotificationRepositoryImpl implements NotificationRepository {
	async getNotifications(params?: NotificationListParams): Promise<Page<StaffNotification>> {
		const res = await httpClient.get<NotificationListApiResponse>(
				`${NOTIFICATION_ENDPOINTS.list}${buildListQuery(params)}`);
		return {
			items: res.notifications.map(toStaffNotification).filter((n): n is StaffNotification => n !== null),
			nextCursor: res.nextCursor,
			prevCursor: res.prevCursor,
		};
	}

	async getUnreadCount(): Promise<number> {
		const res = await httpClient.get<UnreadCountApiResponse>(NOTIFICATION_ENDPOINTS.unreadCount);
		return res.count;
	}

	async markRead(notificationId: string): Promise<void> {
		await httpClient.patch<unknown>(NOTIFICATION_ENDPOINTS.read, {notificationId});
	}

	async markAllRead(): Promise<void> {
		await httpClient.patch<unknown>(NOTIFICATION_ENDPOINTS.readAll, {});
	}

	subscribe(handlers: NotificationStreamHandlers, signal: AbortSignal): Promise<void> {
		return openEventStream(NOTIFICATION_ENDPOINTS.stream, {
			onOpen: handlers.onOpen,
			onEvent: ({event, data}) => {
				if (event === EVICTED_STREAM_EVENT) {
					handlers.onEvicted();
					return;
				}
				if (event !== NOTIFICATION_STREAM_EVENT) return;
				const notification = toStaffNotification(JSON.parse(data) as NotificationApiItem);
				if (notification) handlers.onNotification(notification);
			},
		}, signal);
	}
}

export const notificationRepository = new NotificationRepositoryImpl();
