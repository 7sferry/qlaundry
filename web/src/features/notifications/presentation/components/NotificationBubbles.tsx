/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {FC} from 'react';
import {Bell, X} from 'lucide-react';
import {useNotifications} from '../useNotifications';
import NotificationMessage from './NotificationMessage';

const NotificationBubbles: FC = () => {
	const {bubbles, openNotification, dismissBubble} = useNotifications();

	return (
			<div className="notification-bubbles" aria-live="polite">
				{bubbles.map((notification) => (
						<div key={notification.id} className="notification-bubble" role="status">
							<button type="button" className="notification-bubble__body"
							        onClick={() => openNotification(notification)}>
								<span className="notification-bubble__icon"><Bell size={16}/></span>
								<span className="notification-bubble__text">
									<span><NotificationMessage notification={notification}/></span>
									<small>Just now</small>
								</span>
							</button>
							<button type="button" className="notification-bubble__dismiss" aria-label="Dismiss"
							        onClick={() => dismissBubble(notification.id)}>
								<X size={14}/>
							</button>
						</div>
				))}
			</div>
	);
};

export default NotificationBubbles;
