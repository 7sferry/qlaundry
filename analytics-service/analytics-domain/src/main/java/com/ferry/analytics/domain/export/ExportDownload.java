package com.ferry.analytics.domain.export;

import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record ExportDownload(String url, Instant expiresAt){
}
