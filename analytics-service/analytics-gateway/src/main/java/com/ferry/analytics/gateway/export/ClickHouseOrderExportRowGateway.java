package com.ferry.analytics.gateway.export;

import com.clickhouse.client.api.data_formats.ClickHouseBinaryFormatReader;
import com.ferry.analytics.core.export.order.generate.OrderExportRowGateway;
import com.ferry.analytics.domain.export.OrderExport;
import com.ferry.analytics.domain.export.OrderExportRow;
import com.ferry.analytics.gateway.common.AnalyticStore;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class ClickHouseOrderExportRowGateway implements OrderExportRowGateway{
	private static final String CODE_SEPARATOR = ", ";
	private static final String ROWS_QUERY = """
			SELECT
			    o.order_number AS order_number,
			    ifNull(o.customer_name, '') AS customer_name,
			    o.service_name AS service_name,
			    o.unit AS unit,
			    toDecimal64(o.unit_price, 2) AS unit_price,
			    toInt64(o.quantity) AS quantity,
			    toInt64(isNull(o.weight_kg)) AS no_weight,
			    ifNull(o.weight_kg, 0) AS weight_kg,
			    toDecimal64(o.subtotal, 2) AS subtotal,
			    toDecimal64(o.discount, 2) AS discount,
			    toDecimal64(o.total_price, 2) AS total_price,
			    o.priority AS priority,
			    o.status AS status,
			    p.codes AS promo_codes,
			    toUnixTimestamp64Milli(o.created_at) AS created_at,
			    ifNull(toUnixTimestamp64Milli(o.completed_at), 0) AS completed_at
			FROM (
			    SELECT *
			    FROM orders_current FINAL
			    WHERE tenant_id = {tenantId:String}
			      AND deleted = 0
			      AND created_at >= {from:DateTime64(3, 'UTC')}
			      AND created_at < {to:DateTime64(3, 'UTC')}
			) AS o
			LEFT JOIN (
			    SELECT order_id, arrayStringConcat(arraySort(groupArray(code)), ', ') AS codes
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
			    GROUP BY order_id
			) AS p ON p.order_id = o.order_id
			ORDER BY o.created_at, o.order_id
			LIMIT {limit:UInt32}
			SETTINGS do_not_merge_across_partitions_select_final = 1
			""";

	private final AnalyticStore store;

	@Override
	public void streamRows(OrderExport export, int limit, Consumer<OrderExportRow> consumer){
		Map<String, Object> params = Map.of(
				"tenantId", export.tenantId(),
				"from", store.dateTime(export.fromInstant()),
				"to", store.dateTime(export.toExclusiveInstant()),
				"limit", String.valueOf(limit));
		store.stream(ROWS_QUERY, params, reader -> consumer.accept(construct(reader)));
	}

	private static OrderExportRow construct(ClickHouseBinaryFormatReader reader){
		String customerName = reader.getString("customer_name");
		long completedAt = reader.getLong("completed_at");
		return new OrderExportRow(reader.getString("order_number"),
				customerName.isEmpty() ? null : customerName,
				reader.getString("service_name"),
				reader.getString("unit"),
				reader.getBigDecimal("unit_price"),
				(int) reader.getLong("quantity"),
				reader.getLong("no_weight") == 1 ? null : reader.getDouble("weight_kg"),
				reader.getBigDecimal("subtotal"),
				reader.getBigDecimal("discount"),
				reader.getBigDecimal("total_price"),
				reader.getString("priority"),
				reader.getString("status"),
				codes(reader.getString("promo_codes")),
				Instant.ofEpochMilli(reader.getLong("created_at")),
				completedAt == 0 ? null : Instant.ofEpochMilli(completedAt));
	}

	private static List<String> codes(String joined){
		if(joined == null || joined.isEmpty()){
			return List.of();
		}
		return Arrays.asList(joined.split(CODE_SEPARATOR));
	}
}
