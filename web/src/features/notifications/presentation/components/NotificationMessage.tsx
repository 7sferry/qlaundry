/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {FC} from 'react';
import type {StaffNotification} from '../../domain/Notification';

const UNKNOWN_ACTOR = 'A staff member';

const NotificationMessage: FC<{ notification: StaffNotification }> = ({notification}) => {
	if (notification.selfAssigned) {
		return <>You assigned yourself to order <strong>{notification.orderNumber}</strong></>;
	}
	return (
			<>
				<strong>{notification.actorName ?? UNKNOWN_ACTOR}</strong> assigned you to order{' '}
				<strong>{notification.orderNumber}</strong>
			</>
	);
};

export default NotificationMessage;
