package igloo.difference;

import org.iglooproject.jpa.more.autoconfigure.JpaMoreAutoConfiguration;
import org.iglooproject.jpa.more.business.difference.factory.DefaultHistoryDifferenceFactory;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceService;
import org.iglooproject.jpa.more.business.history.service.HistoryEntityResourceKeyServiceImpl;
import org.iglooproject.jpa.more.business.history.service.IHistoryEntityResourceKeyService;
import org.iglooproject.jpa.more.business.history.transaction.HistoryLogTransactionSynchronizationTaskMerger;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
@AutoConfiguration(after = JpaMoreAutoConfiguration.class)
@ConditionalOnBean(JpaMoreAutoConfiguration.class)
public class HistoryLogAutoConfiguration {

  @SuppressWarnings("rawtypes")
  @Bean
  @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
  public DefaultHistoryDifferenceFactory<?> defaultHistoryDifferenceFactory() {
    return new DefaultHistoryDifferenceFactory();
  }

  @Bean
  public HistoryLogTransactionSynchronizationTaskMerger
      historyLogTransactionSynchronizationTaskMerger() {
    return new HistoryLogTransactionSynchronizationTaskMerger();
  }

  @Bean
  @ConditionalOnMissingBean
  public IHistoryEntityResourceKeyService historyEntityResourceKeyService(
      ObjectProvider<IDifferenceService<?>> differenceServices) {
    return new HistoryEntityResourceKeyServiceImpl(differenceServices.orderedStream().toList());
  }
}
