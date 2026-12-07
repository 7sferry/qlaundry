/************************
 * Made by [MR Ferry™]  *
 * on September 2026     *
 ************************/

import type {AvatarUploadTicket} from '@/core/media/avatarImage';
import type {Tenant, UpdateTenantInput} from './Tenant';

export interface TenantRepository {
	getTenant(): Promise<Tenant>;

	updateTenant(input: UpdateTenantInput): Promise<Tenant>;

	requestAvatarUpload(contentType: string, contentLength: number): Promise<AvatarUploadTicket>;

	confirmAvatar(objectKey: string): Promise<string>;

	deleteAvatar(): Promise<void>;
}
