package org.iglooproject.jpa.migration.rowmapper;

import igloo.jpa.batch.monitor.ProcessorMonitorContext;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class AbstractResultRowMapper<T> extends AbstractRowMapper<RowResult> {

  private final T results;

  protected AbstractResultRowMapper(T results) {
    this.results = results;
  }

  @Override
  public final RowResult mapRow(ResultSet rs, int rowNum) throws SQLException {
    RowResult result = doMapRow(rs, rowNum);
    ProcessorMonitorContext context = ProcessorMonitorContext.get();
    AtomicInteger counter =
        switch (result) {
          case DONE -> context.getDoneItems();
          case DONE_WITH_ERROR, FAILED -> context.getFailedItems();
          case NOT_APPLICABLE -> context.getIgnoredItems();
        };
    counter.incrementAndGet();
    return result;
  }

  public T getResults() {
    return results;
  }

  protected abstract RowResult doMapRow(ResultSet rs, int rowNum) throws SQLException;
}
