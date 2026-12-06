/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useContext} from 'react';
import {NotificationContext, type NotificationContextType} from './notificationContext';

export function useNotifications(): NotificationContextType {
	const context = useContext(NotificationContext);
	if (!context) throw new Error('useNotifications must be used inside NotificationProvider');
	return context;
}
