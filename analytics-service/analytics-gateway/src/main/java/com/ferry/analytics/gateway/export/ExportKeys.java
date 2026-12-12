package com.ferry.analytics.gateway.export;

import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportKeys(String streamKey, String jobKeyPrefix, String activeKeyPrefix, Duration activeTtl){
}
