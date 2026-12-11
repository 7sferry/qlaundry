/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {FC} from 'react';
import type {StaffNotification} from '../../domain/Notification';

const UNKNOWN_ACTOR = 'A staff member';

const NotificationMessage: FC<{ notification: StaffNotification }> = ({notification}) => {
	if (notification.type === 'order_export_ready') {
		return <>Your order export for <strong>{notification.referenceNumber}</strong> is ready to download</>;
	}
	if (notification.type === 'order_export_failed') {
		return <>Your order export for <strong>{notification.referenceNumber}</strong> failed. Try exporting again.</>;
	}
	if (notification.type === 'promotion_export_ready') {
		return <>Your promotion export for <strong>{notification.referenceNumber}</strong> is ready to download</>;
	}
	if (notification.type === 'promotion_export_failed') {
		return <>Your promotion export for <strong>{notification.referenceNumber}</strong> failed. Try exporting again.</>;
	}
	if (notification.selfAssigned) {
		return <>You assigned yourself to order <strong>{notification.referenceNumber}</strong></>;
	}
	return (
			<>
				<strong>{notification.actorName ?? UNKNOWN_ACTOR}</strong> assigned you to order{' '}
				<strong>{notification.referenceNumber}</strong>
			</>
	);
};

export default NotificationMessage;
