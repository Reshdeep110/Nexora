package com.nexora.service;

import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class Reports {

  private final JdbcTemplate sql;

  public Reports(JdbcTemplate db) {
    sql = db;
  }

  public Map<String, Object> inventory() {
    var data = new LinkedHashMap<String, Object>(
      sql.queryForMap(
        """
        select count(*) as "productCount",coalesce(sum(quantity),0) as "stockUnits",
         count(*) filter(where quantity between 1 and 9) as low,
         count(*) filter(where quantity=0) as empty from inventory
        """
      )
    );
    data.put(
      "recent",
      sql.queryForList(
        "select p.name,m.quantity_delta as delta,m.reason,m.created_at as time from stock_movements m join products p on p.id=m.product_id order by m.id desc limit 6"
      )
    );
    return data;
  }

  public Map<String, Object> orders(
    String owner,
    LocalDate from,
    LocalDate to
  ) {
    if (to.isBefore(from)) throw new IllegalArgumentException();
    String filter =
      " from customer_orders o join customers c on o.customer_id=c.id where o.created_at>=? and o.created_at<?" +
      (owner == null
        ? ""
        : " and c.user_id=(select id from app_users where email=?)");
    List<Object> args = new ArrayList<>(
      List.of(
        from.atStartOfDay().atOffset(ZoneOffset.UTC),
        to.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)
      )
    );
    if (owner != null) args.add(owner);
    var statuses = new LinkedHashMap<String, Long>();
    for (var s : com.nexora.enums.OrderStatus.values())
      statuses.put(s.name(), 0L);
    sql.query(
      "select status,count(*)" + filter + " group by status",
      rs -> {
        statuses.put(rs.getString(1), rs.getLong(2));
      },
      args.toArray()
    );
    var trends = sql.queryForList(
      "select date(o.created_at at time zone 'UTC') as day,count(*) as orders" +
        filter +
        " group by 1 order by 1 desc limit 30",
      args.toArray()
    );
    Collections.reverse(trends);
    return Map.of(
      "ordersByStatus",
      statuses,
      "orderCount",
      statuses.values().stream().mapToLong(Long::longValue).sum(),
      "trend",
      trends,
      "deliveredValue",
      sql.queryForObject(
        "select coalesce(sum(total_amount),0)" +
          filter +
          " and status='DELIVERED'",
        java.math.BigDecimal.class,
        args.toArray()
      )
    );
  }

  public Map<String, Object> summary() {
    var m = inventory();
    m.putAll(orders(null, LocalDate.of(1, 1, 1), LocalDate.of(9999, 1, 1)));
    m.put(
      "customerCount",
      sql.queryForObject("select count(*) from customers", Long.class)
    );
    m.put(
      "productCount",
      sql.queryForObject("select count(*) from products", Long.class)
    );
    return m;
  }
}
