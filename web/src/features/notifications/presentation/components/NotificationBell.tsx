/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {type FC, useEffect, useRef, useState} from 'react';
import {Bell, ClipboardList, FileSpreadsheet} from 'lucide-react';
import {formatRelative} from '@/core/utils/format';
import {useNotifications} from '../useNotifications';
import NotificationMessage from './NotificationMessage';

const MAX_BADGE_COUNT = 9;

const NotificationBell: FC = () => {
	const {
		notifications, unreadCount, hasMore, loading, loadingMore, error, loadMore, markAllRead, openNotification,
	} = useNotifications();
	const [open, setOpen] = useState(false);
	const wrapRef = useRef<HTMLDivElement>(null);

	useEffect(() => {
		if (!open) return;
		const handleClickOutside = (e: MouseEvent) => {
			if (wrapRef.current && !wrapRef.current.contains(e.target as Node)) setOpen(false);
		};
		document.addEventListener('mousedown', handleClickOutside);
		return () => document.removeEventListener('mousedown', handleClickOutside);
	}, [open]);

	const badge = unreadCount > MAX_BADGE_COUNT ? `${MAX_BADGE_COUNT}+` : String(unreadCount);

	const renderList = () => {
		if (loading) return <div className="notification-panel__empty">Loading…</div>;
		if (error && notifications.length === 0) return <div className="notification-panel__empty">{error}</div>;
		if (notifications.length === 0) return <div className="notification-panel__empty">No notifications yet</div>;
		return notifications.map((notification) => (
				<button key={notification.id} type="button"
				        className={`notification-item${notification.read ? '' : ' notification-item--unread'}`}
				        onClick={() => {
					        setOpen(false);
					        openNotification(notification);
				        }}>
					<span className="notification-item__icon">
						{notification.type === 'order_staff_assigned' ? <ClipboardList size={16}/> : <FileSpreadsheet size={16}/>}
					</span>
					<span className="notification-item__body">
						<span className="notification-item__text"><NotificationMessage notification={notification}/></span>
						<small>{formatRelative(notification.createdAt)}</small>
					</span>
					{!notification.read && <span className="notification-item__dot" aria-label="Unread"/>}
				</button>
		));
	};

	return (
			<div className="notification-bell" ref={wrapRef}>
				<button type="button" className="notification-bell__trigger" aria-expanded={open}
				        aria-label={unreadCount > 0 ? `Notifications, ${unreadCount} unread` : 'Notifications'}
				        onClick={() => setOpen((prev) => !prev)}>
					<Bell size={18}/>
					{unreadCount > 0 && <span className="notification-bell__badge">{badge}</span>}
				</button>
				{open && (
						<div className="notification-panel" role="dialog" aria-label="Notifications">
							<div className="notification-panel__header">
								<strong>Notifications</strong>
								<button type="button" className="notification-panel__mark-all" disabled={unreadCount === 0}
								        onClick={() => void markAllRead()}>
									Mark all as read
								</button>
							</div>
							<div className="notification-panel__list">{renderList()}</div>
							{hasMore && (
									<button type="button" className="notification-panel__more" disabled={loadingMore}
									        onClick={() => void loadMore()}>
										{loadingMore ? 'Loading…' : 'Load more'}
									</button>
							)}
						</div>
				)}
			</div>
	);
};

export default NotificationBell;
