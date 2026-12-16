package com.ferry.user.toolsservice;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public final class UserToolsProfile{
	public static final String CRYPTO_BACKFILL = "backfill";
	public static final String ANALYTICS_BACKFILL = "analytics-backfill";
	public static final String SCHEDULERS = "!" + CRYPTO_BACKFILL + " & !" + ANALYTICS_BACKFILL;

	private UserToolsProfile(){
	}

	public static boolean isOneShot(String[] activeProfiles){
		for(String profile : activeProfiles){
			if(CRYPTO_BACKFILL.equals(profile) || ANALYTICS_BACKFILL.equals(profile)){
				return true;
			}
		}
		return false;
	}

}
