package test;

import static org.assertj.core.api.Assertions.assertThat;

import org.iglooproject.jpa.business.generic.model.GenericEntityReference;
import org.iglooproject.jpa.more.business.history.model.embeddable.HistoryValue;
import org.iglooproject.jpa.more.business.history.service.IHistoryEntityResourceKeyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import test.business.model.TestData;

@SpringBootTestDifference
class TestHistoryEntityResourceKeyServiceDatabase {

  @Autowired IHistoryEntityResourceKeyService historyEntityResourceKeyService;

  @Test
  void testGetEntityResourceKey_Ok() {
    HistoryValue value = new HistoryValue("label", GenericEntityReference.of(TestData.class, 1L));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isEqualTo(".testData");
  }
}
