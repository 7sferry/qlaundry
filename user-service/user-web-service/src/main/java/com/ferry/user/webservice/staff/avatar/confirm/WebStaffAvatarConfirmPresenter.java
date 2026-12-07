package com.ferry.user.webservice.staff.avatar.confirm;

import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmPresenter;
import com.ferry.user.core.staff.avatar.confirm.StaffAvatarConfirmResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffAvatarConfirmPresenter implements StaffAvatarConfirmPresenter{
	private ResponseEntity<StaffAvatarConfirmRestResponse> responseEntity;

	@Override
	public void present(StaffAvatarConfirmResponse response){
		responseEntity = ResponseEntity.ok(new StaffAvatarConfirmRestResponse(response.avatarUrl()));
	}

}
