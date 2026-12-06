package com.ferry.notification.webservice.staffnotification.unreadcount;

import com.ferry.notification.core.staffnotification.unreadcount.StaffNotificationUnreadCountUseCase;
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
public class StaffNotificationUnreadCountController{
	private final StaffNotificationUnreadCountUseCase staffNotificationUnreadCountUseCase;

	@Transactional(readOnly = true)
	@GetMapping("/notification/unreadCount")
	public ResponseEntity<?> getUnreadCount(@AuthenticationPrincipal NotificationAuthPrincipal principal){
		WebStaffNotificationUnreadCountPresenter presenter = new WebStaffNotificationUnreadCountPresenter();
		staffNotificationUnreadCountUseCase.execute(principal, presenter);
		return presenter.getResponseEntity();
	}

}
