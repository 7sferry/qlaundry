package com.ferry.analytics.gateway.export;

import com.clickhouse.client.api.data_formats.ClickHouseBinaryFormatReader;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportCell;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportRow;
import com.ferry.analytics.gateway.common.AnalyticStore;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class ClickHousePromotionExportSource implements ExportSource{
	private static final List<String> COLUMNS = List.of("Code", "Name", "Type", "Active", "Combinable",
			"Usage limit", "Starts at", "Ends at", "Redemptions", "Discount given", "Order revenue");
	private static final String ROWS_QUERY = """
			SELECT
			    p.code AS code,
			    p.name AS name,
			    p.type AS type,
			    toInt64(p.active) AS active,
			    toInt64(p.combinable) AS combinable,
			    toInt64(isNull(p.usage_limit)) AS no_usage_limit,
			    toInt64(ifNull(p.usage_limit, 0)) AS usage_limit,
			    toUnixTimestamp64Milli(p.start_at) AS start_at,
			    toUnixTimestamp64Milli(p.end_at) AS end_at,
			    toInt64(r.redemptions) AS redemptions,
			    toDecimal64(r.discount, 2) AS discount,
			    toDecimal64(r.revenue, 2) AS revenue
			FROM (
			    SELECT promotion_id, code, name, type, active, combinable, usage_limit, start_at, end_at
			    FROM promotions_current FINAL
			    WHERE tenant_id = {tenantId:String}
			      AND deleted = 0
			) AS p
			LEFT JOIN (
			    SELECT
			        op.promotion_id AS promotion_id,
			        count() AS redemptions,
			        sum(op.discount_amount) AS discount,
			        sum(o.total_price) AS revenue
			    FROM (
			        SELECT order_id, promotion_id, discount_amount
			        FROM order_promotions FINAL
			        WHERE tenant_id = {tenantId:String}
			          AND deleted = 0
			          AND order_id IN (
			              SELECT order_id
			              FROM orders_current
			              WHERE tenant_id = {tenantId:String}
			                AND created_at >= {from:DateTime64(3, 'UTC')}
			                AND created_at < {to:DateTime64(3, 'UTC')}
			          )
			    ) AS op
			    INNER JOIN (
			        SELECT order_id, total_price
			        FROM orders_current FINAL
			        WHERE tenant_id = {tenantId:String}
			          AND deleted = 0
			          AND status != 'CANCELLED'
			          AND created_at >= {from:DateTime64(3, 'UTC')}
			          AND created_at < {to:DateTime64(3, 'UTC')}
			    ) AS o ON o.order_id = op.order_id
			    GROUP BY op.promotion_id
			) AS r ON r.promotion_id = p.promotion_id
			WHERE (p.start_at < {to:DateTime64(3, 'UTC')} AND p.end_at > {from:DateTime64(3, 'UTC')})
			   OR r.redemptions > 0
			ORDER BY p.start_at, p.code
			SETTINGS do_not_merge_across_partitions_select_final = 1
			""";

	private final AnalyticStore store;

	@Override
	public ExportKind kind(){
		return ExportKind.PROMOTION;
	}

	@Override
	public List<String> columns(){
		return COLUMNS;
	}

	@Override
	public void streamRows(Export export, Consumer<ExportRow> consumer){
		Map<String, Object> params = Map.of(
				"tenantId", export.tenantId(),
				"from", store.dateTime(export.fromInstant()),
				"to", store.dateTime(export.toExclusiveInstant()));
		store.stream(ROWS_QUERY, params, reader -> consumer.accept(construct(reader)));
	}

	private static ExportRow construct(ClickHouseBinaryFormatReader reader){
		return ExportRow.of(
				ExportCell.text(reader.getString("code")),
				ExportCell.text(reader.getString("name")),
				ExportCell.text(reader.getString("type")),
				ExportCell.yesNo(reader.getLong("active") == 1),
				ExportCell.yesNo(reader.getLong("combinable") == 1),
				reader.getLong("no_usage_limit") == 1 ? ExportCell.empty() :
						ExportCell.number(reader.getLong("usage_limit")),
				ExportCell.dateTime(Instant.ofEpochMilli(reader.getLong("start_at"))),
				ExportCell.dateTime(Instant.ofEpochMilli(reader.getLong("end_at"))),
				ExportCell.number(reader.getLong("redemptions")),
				ExportCell.money(orZero(reader.getBigDecimal("discount"))),
				ExportCell.money(orZero(reader.getBigDecimal("revenue"))));
	}

	private static BigDecimal orZero(BigDecimal value){
		return value == null ? BigDecimal.ZERO : value;
	}
}
