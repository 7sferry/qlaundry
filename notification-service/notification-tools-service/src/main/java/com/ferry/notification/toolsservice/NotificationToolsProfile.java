package com.ferry.notification.toolsservice;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public final class NotificationToolsProfile{
	public static final String CRYPTO_BACKFILL = "backfill";
	public static final String SCHEDULERS = "!" + CRYPTO_BACKFILL;

	private NotificationToolsProfile(){
	}

	public static boolean isOneShot(String[] activeProfiles){
		for(String profile : activeProfiles){
			if(CRYPTO_BACKFILL.equals(profile)){
				return true;
			}
		}
		return false;
	}

}
