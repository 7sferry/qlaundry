package com.ferry.order.core.notification.sweep;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderNotificationOutboxSweepResponse(
	int republished,
	int failed){

	public boolean isEmpty(){
		return republished == 0 && failed == 0;
	}

}
