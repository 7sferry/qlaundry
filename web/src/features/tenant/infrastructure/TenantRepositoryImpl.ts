/************************
 * Made by [MR Ferry™]  *
 * on September 2026     *
 ************************/

import {httpClient} from '@/core/http/httpClient';
import type {AvatarUploadTicket} from '@/core/media/avatarImage';
import type {TenantRepository} from '../domain/TenantRepository';
import type {Tenant, UpdateTenantInput} from '../domain/Tenant';
import {TENANT_ENDPOINTS} from './tenantEndpoints';

interface TenantApiResponse {
	tenantName: string;
	description: string | null;
	timeZone: string;
}

function toTenant(res: TenantApiResponse): Tenant {
	return {
		tenantName: res.tenantName,
		description: res.description ?? undefined,
		timeZone: res.timeZone,
	};
}

export class TenantRepositoryImpl implements TenantRepository {
	async getTenant(): Promise<Tenant> {
		const res = await httpClient.get<TenantApiResponse>(TENANT_ENDPOINTS.detail);
		return toTenant(res);
	}

	async updateTenant(input: UpdateTenantInput): Promise<Tenant> {
		const res = await httpClient.put<TenantApiResponse>(TENANT_ENDPOINTS.update, {
			tenantName: input.tenantName,
			description: input.description || undefined,
			timeZone: input.timeZone,
		});
		return toTenant(res);
	}

	async requestAvatarUpload(contentType: string, contentLength: number): Promise<AvatarUploadTicket> {
		return httpClient.post<AvatarUploadTicket>(TENANT_ENDPOINTS.avatarUploadUrl, {contentType, contentLength});
	}

	async confirmAvatar(objectKey: string): Promise<string> {
		const res = await httpClient.post<{ avatarUrl: string }>(TENANT_ENDPOINTS.avatarConfirm, {objectKey});
		return res.avatarUrl;
	}

	async deleteAvatar(): Promise<void> {
		await httpClient.delete<{ message: string }>(TENANT_ENDPOINTS.avatarDelete);
	}
}

export const tenantRepository = new TenantRepositoryImpl();
