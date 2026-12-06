/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {createContext} from 'react';
import type {StaffNotification} from '../domain/Notification';

export interface NotificationContextType {
	notifications: StaffNotification[];
	unreadCount: number;
	hasMore: boolean;
	loading: boolean;
	loadingMore: boolean;
	error: string | null;
	bubbles: StaffNotification[];
	loadMore: () => Promise<void>;
	markAllRead: () => Promise<void>;
	openNotification: (notification: StaffNotification) => void;
	dismissBubble: (notificationId: string) => void;
}

export const NotificationContext = createContext<NotificationContextType | undefined>(undefined);
