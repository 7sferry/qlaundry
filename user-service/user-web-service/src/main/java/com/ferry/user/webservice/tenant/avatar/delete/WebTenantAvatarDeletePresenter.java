package com.ferry.user.webservice.tenant.avatar.delete;

import com.ferry.user.core.tenant.avatar.delete.TenantAvatarDeletePresenter;
import com.ferry.user.core.tenant.avatar.delete.TenantAvatarDeleteResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebTenantAvatarDeletePresenter implements TenantAvatarDeletePresenter{
	private ResponseEntity<TenantAvatarDeleteRestResponse> responseEntity;

	@Override
	public void present(TenantAvatarDeleteResponse response){
		responseEntity = ResponseEntity.ok(new TenantAvatarDeleteRestResponse("Avatar deleted"));
	}

}
