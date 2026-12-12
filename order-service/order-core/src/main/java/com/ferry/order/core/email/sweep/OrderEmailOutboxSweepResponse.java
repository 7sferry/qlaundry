package com.ferry.order.core.email.sweep;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderEmailOutboxSweepResponse(
	int republished,
	int failed){

	public boolean isEmpty(){
		return republished == 0 && failed == 0;
	}

}
