package com.ferry.notification.webservice.staffnotification.list;

import com.ferry.notification.core.staffnotification.list.StaffNotificationListRequest;
import com.ferry.notification.core.staffnotification.list.StaffNotificationListUseCase;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class StaffNotificationListController{
	private final StaffNotificationListUseCase staffNotificationListUseCase;

	@Transactional(readOnly = true)
	@GetMapping("/notification/list")
	public ResponseEntity<?> getList(StaffNotificationListRequest request,
	                                 @AuthenticationPrincipal NotificationAuthPrincipal principal){
		WebStaffNotificationListPresenter presenter = new WebStaffNotificationListPresenter();
		staffNotificationListUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
