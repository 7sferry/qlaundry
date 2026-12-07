package com.ferry.user.webservice.staff.avatar.delete;

import com.ferry.user.core.staff.avatar.delete.StaffAvatarDeletePresenter;
import com.ferry.user.core.staff.avatar.delete.StaffAvatarDeleteResponse;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebStaffAvatarDeletePresenter implements StaffAvatarDeletePresenter{
	private ResponseEntity<StaffAvatarDeleteRestResponse> responseEntity;

	@Override
	public void present(StaffAvatarDeleteResponse response){
		responseEntity = ResponseEntity.ok(new StaffAvatarDeleteRestResponse("Avatar deleted"));
	}

}
