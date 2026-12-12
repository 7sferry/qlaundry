package com.ferry.analytics.gateway.export;

import com.clickhouse.client.api.data_formats.ClickHouseBinaryFormatReader;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportCell;
import com.ferry.analytics.domain.export.ExportKind;
import com.ferry.analytics.domain.export.ExportRow;
import com.ferry.analytics.domain.export.OrderExportFilter;
import com.ferry.analytics.gateway.common.AnalyticStore;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class ClickHouseOrderExportSource implements ExportSource{
	private static final List<String> COLUMNS = List.of("Order number", "Customer", "Service", "Unit", "Unit price",
			"Quantity", "Weight (kg)", "Subtotal", "Discount", "Total", "Promo codes", "Priority", "Status",
			"Created at", "Completed at");
	private static final int WEIGHT_SCALE = 2;
	private static final String SERVICE_ID_SEPARATOR = ",";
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
			      AND ({serviceIds:String} = '' OR has(splitByChar(',', {serviceIds:String}), service_id))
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
			            AND ({serviceIds:String} = '' OR has(splitByChar(',', {serviceIds:String}), service_id))
			      )
			    GROUP BY order_id
			) AS p ON p.order_id = o.order_id
			ORDER BY o.created_at, o.order_id
			SETTINGS do_not_merge_across_partitions_select_final = 1
			""";

	private final AnalyticStore store;

	@Override
	public ExportKind kind(){
		return ExportKind.ORDER;
	}

	@Override
	public List<String> columns(){
		return COLUMNS;
	}

	@Override
	public void streamRows(Export export, Consumer<ExportRow> consumer){
		OrderExportFilter filter = (OrderExportFilter) export.filter();
		Map<String, Object> params = Map.of(
				"tenantId", export.tenantId(),
				"from", store.dateTime(export.fromInstant()),
				"to", store.dateTime(export.toExclusiveInstant()),
				"serviceIds", String.join(SERVICE_ID_SEPARATOR, filter.serviceIds()));
		store.stream(ROWS_QUERY, params, reader -> consumer.accept(construct(reader)));
	}

	private static ExportRow construct(ClickHouseBinaryFormatReader reader){
		long completedAt = reader.getLong("completed_at");
		return ExportRow.of(
				ExportCell.text(reader.getString("order_number")),
				ExportCell.text(reader.getString("customer_name")),
				ExportCell.text(reader.getString("service_name")),
				ExportCell.text(reader.getString("unit")),
				ExportCell.money(reader.getBigDecimal("unit_price")),
				ExportCell.number(reader.getLong("quantity")),
				reader.getLong("no_weight") == 1 ? ExportCell.empty() :
						ExportCell.decimal(reader.getDouble("weight_kg"), WEIGHT_SCALE),
				ExportCell.money(reader.getBigDecimal("subtotal")),
				ExportCell.money(reader.getBigDecimal("discount")),
				ExportCell.money(reader.getBigDecimal("total_price")),
				ExportCell.text(reader.getString("promo_codes")),
				ExportCell.text(reader.getString("priority")),
				ExportCell.text(reader.getString("status")),
				ExportCell.dateTime(Instant.ofEpochMilli(reader.getLong("created_at"))),
				completedAt == 0 ? ExportCell.empty() : ExportCell.dateTime(Instant.ofEpochMilli(completedAt)));
	}
}
