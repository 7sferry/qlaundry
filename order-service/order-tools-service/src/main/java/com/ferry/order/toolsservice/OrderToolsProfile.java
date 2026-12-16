package com.ferry.order.toolsservice;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public final class OrderToolsProfile{
	public static final String ANALYTICS_BACKFILL = "analytics-backfill";
	public static final String SCHEDULERS = "!" + ANALYTICS_BACKFILL;

	private OrderToolsProfile(){
	}

	public static boolean isOneShot(String[] activeProfiles){
		for(String profile : activeProfiles){
			if(ANALYTICS_BACKFILL.equals(profile)){
				return true;
			}
		}
		return false;
	}

}
