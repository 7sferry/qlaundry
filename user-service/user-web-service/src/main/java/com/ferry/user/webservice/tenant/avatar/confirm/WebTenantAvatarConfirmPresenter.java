package com.ferry.user.webservice.tenant.avatar.confirm;

import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmPresenter;
import com.ferry.user.core.tenant.avatar.confirm.TenantAvatarConfirmResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebTenantAvatarConfirmPresenter implements TenantAvatarConfirmPresenter{
	private ResponseEntity<TenantAvatarConfirmRestResponse> responseEntity;

	@Override
	public void present(TenantAvatarConfirmResponse response){
		responseEntity = ResponseEntity.ok(new TenantAvatarConfirmRestResponse(response.avatarUrl()));
	}

}
