/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {type FC, type ReactNode, useCallback, useEffect, useRef, useState} from 'react';
import {useNavigate} from 'react-router-dom';
import {useToast} from '@/core/ui';
import {HttpError} from '@/core/http/HttpError';
import {useOrderExport} from '@/features/orders/presentation/useOrders';
import {usePromotionExport} from '@/features/promotions/presentation/usePromotionList';
import {NOTIFICATION_PAGE_SIZE, type StaffNotification} from '../domain/Notification';
import {notificationUseCases} from '../application/NotificationUseCases';
import {notificationRepository} from '../infrastructure/NotificationRepositoryImpl';
import {NotificationContext} from './notificationContext';
import NotificationBubbles from './components/NotificationBubbles';

const useCases = notificationUseCases(notificationRepository);

const BUBBLE_LIFETIME_MS = 6000;
const RETRY_BASE_MS = 1000;
const RETRY_MAX_MS = 30000;
const HIDDEN_DISCONNECT_MS = 60000;

function wait(ms: number, signal: AbortSignal): Promise<void> {
	return new Promise((resolve) => {
		const timer = setTimeout(resolve, ms);
		signal.addEventListener('abort', () => {
			clearTimeout(timer);
			resolve();
		}, {once: true});
	});
}

function nextVisible(signal: AbortSignal): Promise<void> {
	return new Promise((resolve) => {
		const onChange = () => {
			if (!document.hidden) finish();
		};
		const finish = () => {
			document.removeEventListener('visibilitychange', onChange);
			signal.removeEventListener('abort', finish);
			resolve();
		};
		document.addEventListener('visibilitychange', onChange);
		signal.addEventListener('abort', finish);
	});
}

const NotificationProvider: FC<{ children: ReactNode }> = ({children}) => {
	const navigate = useNavigate();
	const toast = useToast();
	const {downloadExport} = useOrderExport();
	const {downloadExport: downloadPromotionExport} = usePromotionExport();
	const [notifications, setNotifications] = useState<StaffNotification[]>([]);
	const [nextCursor, setNextCursor] = useState<string | null>(null);
	const [unreadCount, setUnreadCount] = useState(0);
	const [loading, setLoading] = useState(true);
	const [loadingMore, setLoadingMore] = useState(false);
	const [error, setError] = useState<string | null>(null);
	const [bubbles, setBubbles] = useState<StaffNotification[]>([]);
	const bubbleTimers = useRef(new Map<string, ReturnType<typeof setTimeout>>());
	const readIds = useRef(new Set<string>());

	const dismissBubble = useCallback((notificationId: string) => {
		clearTimeout(bubbleTimers.current.get(notificationId));
		bubbleTimers.current.delete(notificationId);
		setBubbles((prev) => prev.filter((bubble) => bubble.id !== notificationId));
	}, []);

	const refreshSnapshot = useCallback(() => {
		Promise.all([useCases.listNotifications({pageSize: NOTIFICATION_PAGE_SIZE}), useCases.getUnreadCount()])
				.then(([page, count]) => {
					setNotifications(page.items);
					setNextCursor(page.nextCursor);
					setUnreadCount(count);
					setError(null);
				})
				.catch((err) => setError(err instanceof Error ? err.message : 'Failed to load notifications.'))
				.finally(() => setLoading(false));
	}, []);

	const receive = useCallback((notification: StaffNotification) => {
		setNotifications((prev) => prev.some((n) => n.id === notification.id) ? prev : [notification, ...prev]);
		if (!notification.read) setUnreadCount((count) => count + 1);
		setBubbles((prev) => [...prev, notification]);
		bubbleTimers.current.set(notification.id,
				setTimeout(() => dismissBubble(notification.id), BUBBLE_LIFETIME_MS));
	}, [dismissBubble]);

	useEffect(() => {
		const controller = new AbortController();
		const timers = bubbleTimers.current;
		let connection: AbortController | null = null;
		let hiddenTimer: ReturnType<typeof setTimeout> | undefined;
		const onVisibilityChange = () => {
			clearTimeout(hiddenTimer);
			if (document.hidden) hiddenTimer = setTimeout(() => connection?.abort(), HIDDEN_DISCONNECT_MS);
		};
		document.addEventListener('visibilitychange', onVisibilityChange);
		const run = async () => {
			let attempt = 0;
			while (!controller.signal.aborted) {
				if (document.hidden) {
					await nextVisible(controller.signal);
					continue;
				}
				const current = new AbortController();
				connection = current;
				let evicted = false;
				try {
					await useCases.subscribe({
						onOpen: () => {
							attempt = 0;
							refreshSnapshot();
						},
						onNotification: receive,
						onEvicted: () => {
							evicted = true;
						},
					}, AbortSignal.any([controller.signal, current.signal]));
				} catch (err) {
					if (controller.signal.aborted) return;
					if (current.signal.aborted) {
						attempt = 0;
						continue;
					}
					if (err instanceof HttpError && err.status === 401) return;
					setLoading(false);
					setError(err instanceof Error ? err.message : 'Notifications are unavailable.');
				} finally {
					connection = null;
				}
				if (evicted) {
					attempt = 0;
					await nextVisible(controller.signal);
					continue;
				}
				await wait(Math.min(RETRY_MAX_MS, RETRY_BASE_MS * 2 ** attempt), controller.signal);
				attempt += 1;
			}
		};
		void run();
		return () => {
			controller.abort();
			document.removeEventListener('visibilitychange', onVisibilityChange);
			clearTimeout(hiddenTimer);
			timers.forEach(clearTimeout);
			timers.clear();
		};
	}, [refreshSnapshot, receive]);

	const openTarget = useCallback((notification: StaffNotification) => {
		if (notification.type === 'order_staff_assigned') {
			navigate(`/orders/history?orderId=${encodeURIComponent(notification.referenceId)}`);
			return;
		}
		if (notification.type === 'order_export_failed') {
			navigate('/orders/history');
			return;
		}
		if (notification.type === 'promotion_export_failed') {
			navigate('/promotions');
			return;
		}
		const download = notification.type === 'promotion_export_ready' ? downloadPromotionExport : downloadExport;
		download(notification.referenceId)
				.catch((err) => toast.error(err instanceof Error ? err.message : 'Failed to download the export.'));
	}, [downloadExport, downloadPromotionExport, navigate, toast]);

	const openNotification = useCallback((notification: StaffNotification) => {
		dismissBubble(notification.id);
		openTarget(notification);
		if (notification.read || readIds.current.has(notification.id)) return;
		readIds.current.add(notification.id);
		setNotifications((prev) => prev.map((n) => n.id === notification.id ? {...n, read: true} : n));
		setUnreadCount((count) => Math.max(0, count - 1));
		useCases.markRead(notification.id).catch((err) => {
			readIds.current.delete(notification.id);
			toast.error(err instanceof Error ? err.message : 'Failed to mark the notification as read.');
			refreshSnapshot();
		});
	}, [dismissBubble, openTarget, refreshSnapshot, toast]);

	const markAllRead = useCallback(async () => {
		try {
			await useCases.markAllRead();
			setNotifications((prev) => prev.map((n) => n.read ? n : {...n, read: true}));
			setUnreadCount(0);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to mark notifications as read.');
		}
	}, [toast]);

	const loadMore = useCallback(async () => {
		if (!nextCursor) return;
		setLoadingMore(true);
		try {
			const page = await useCases.listNotifications({after: nextCursor, pageSize: NOTIFICATION_PAGE_SIZE});
			setNotifications((prev) => [...prev, ...page.items.filter((item) => !prev.some((n) => n.id === item.id))]);
			setNextCursor(page.nextCursor);
		} catch (err) {
			toast.error(err instanceof Error ? err.message : 'Failed to load more notifications.');
		} finally {
			setLoadingMore(false);
		}
	}, [nextCursor, toast]);

	return (
			<NotificationContext.Provider value={{
				notifications, unreadCount, hasMore: nextCursor !== null, loading, loadingMore, error, bubbles,
				loadMore, markAllRead, openNotification, dismissBubble,
			}}>
				{children}
				<NotificationBubbles/>
			</NotificationContext.Provider>
	);
};

export default NotificationProvider;
