/************************
 * Made by [MR Ferry™]  *
 * on Juli 2026         *
 ************************/

import type {StaffRole} from '@/features/staff/domain/Staff';

export interface User {
	id: string;
	fullName: string;
	username: string;
	email: string;
	phone?: string;
	staffRole: StaffRole | null;
	outletName?: string;
	tenantName?: string;
	avatarInitials?: string;
	avatarUrl?: string;
	tenantAvatarUrl?: string;
}

export type LoginChallenge = 'CAPTCHA' | 'OTP';

export interface LoginCredentials {
	username: string;
	password: string;
	otp?: string;
	captchaToken?: string;
}

export interface RegisterData {
	fullName: string;
	username: string;
	email: string;
	phone?: string;
	password: string;
	outletName?: string;
	address?: string;
	captchaToken: string;
}

export interface AuthTokens {
	accessToken: string;
	refreshToken?: string;
}

export interface AuthSession {
	user: User;
	tokens: AuthTokens;
}
