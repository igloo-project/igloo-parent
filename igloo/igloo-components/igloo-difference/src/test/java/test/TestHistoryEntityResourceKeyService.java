package test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.List;
import org.iglooproject.functional.Supplier2;
import org.iglooproject.jpa.business.generic.model.GenericEntity;
import org.iglooproject.jpa.business.generic.model.GenericEntityReference;
import org.iglooproject.jpa.more.business.difference.model.Difference;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceEntityResourceKeyProvider;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceService;
import org.iglooproject.jpa.more.business.difference.util.IDifferenceFromReferenceGenerator;
import org.iglooproject.jpa.more.business.history.model.AbstractHistoryDifference;
import org.iglooproject.jpa.more.business.history.model.embeddable.HistoryValue;
import org.iglooproject.jpa.more.business.history.service.HistoryEntityResourceKeyServiceImpl;
import org.junit.jupiter.api.Test;
import test.business.model.TestData;
import test.business.model.TestUser;

class TestHistoryEntityResourceKeyService {

  @Test
  void testConstructor_EntityTypeNotResolvable_IllegalStateException() {
    List<IDifferenceService<?>> differenceServices =
        List.of(new RawDifferenceServiceForTest("raw"));

    assertThatIllegalStateException()
        .isThrownBy(() -> new HistoryEntityResourceKeyServiceImpl(differenceServices))
        .withMessageContaining(RawDifferenceServiceForTest.class.getName());
  }

  @Test
  void testConstructor_EntityResourceKeyNull_IllegalStateException() {
    List<IDifferenceService<?>> differenceServices =
        List.of(new TestDataDifferenceServiceForTest(null));

    assertThatIllegalStateException()
        .isThrownBy(() -> new HistoryEntityResourceKeyServiceImpl(differenceServices))
        .withMessageContaining(TestDataDifferenceServiceForTest.class.getName());
  }

  @Test
  void testGetEntityResourceKey_Ok() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(
                new TestDataDifferenceServiceForTest("testData"),
                new TestUserDifferenceServiceForTest("testUser")));
    HistoryValue value = new HistoryValue("label", GenericEntityReference.of(TestData.class, 1l));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isEqualTo("testData");
  }

  @Test
  void testGetEntityResourceKey_ValueNull() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(new TestDataDifferenceServiceForTest("testData")));

    String result = historyEntityResourceKeyService.getEntityResourceKey(null);

    assertThat(result).isNull();
  }

  @Test
  void testGetEntityResourceKey_ValueNotEntity() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(new TestDataDifferenceServiceForTest("testData")));
    HistoryValue value = new HistoryValue("label", "\"value\"");

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isNull();
  }

  @Test
  void testGetEntityResourceKey_DifferenceServiceOnSuperclass() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(new ParentDataDifferenceServiceForTest("parentData")));
    HistoryValue value =
        new HistoryValue("label", GenericEntityReference.of(ChildDataForTest.class, 1l));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isEqualTo("parentData");
  }

  @Test
  void testGetEntityResourceKey_DifferenceServiceOnClassAndSuperclass() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(
                new ParentDataDifferenceServiceForTest("parentData"),
                new ChildDataDifferenceServiceForTest("childData")));
    HistoryValue value =
        new HistoryValue("label", GenericEntityReference.of(ChildDataForTest.class, 1l));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isEqualTo("childData");
  }

  @Test
  void testGetEntityResourceKey_EntityWithoutDifferenceService() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(new TestDataDifferenceServiceForTest("testData")));
    HistoryValue value = new HistoryValue("label", GenericEntityReference.of(TestUser.class, 1l));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isNull();
  }

  @Test
  void testGetEntityResourceKey_DifferenceServiceNotEntityResourceKeyProvider() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(new TestDataDifferenceServiceWithoutEntityResourceKeyForTest()));
    HistoryValue value = new HistoryValue("label", GenericEntityReference.of(TestData.class, 1l));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isNull();
  }

  @Test
  void testGetEntityResourceKey_DifferenceServiceDuplicated() {
    HistoryEntityResourceKeyServiceImpl historyEntityResourceKeyService =
        new HistoryEntityResourceKeyServiceImpl(
            List.of(
                new TestDataDifferenceServiceForTest("testData"),
                new OtherTestDataDifferenceServiceForTest("otherTestData")));
    HistoryValue value = new HistoryValue("label", GenericEntityReference.of(TestData.class, 1l));

    String result = historyEntityResourceKeyService.getEntityResourceKey(value);

    assertThat(result).isEqualTo("testData");
  }

  private abstract static class AbstractDifferenceServiceForTest<T>
      implements IDifferenceService<T>, IDifferenceEntityResourceKeyProvider {

    private final String entityResourceKey;

    protected AbstractDifferenceServiceForTest(String entityResourceKey) {
      this.entityResourceKey = entityResourceKey;
    }

    @Override
    public IDifferenceFromReferenceGenerator<T> getMainDifferenceGenerator() {
      return null;
    }

    @Override
    public <HD extends AbstractHistoryDifference<HD, ?>> List<HD> toHistoryDifferences(
        Supplier2<HD> historyDifferenceSupplier, Difference<T> rootDifference) {
      return List.of();
    }

    @Override
    public String getEntityResourceKey() {
      return entityResourceKey;
    }
  }

  private static class TestDataDifferenceServiceForTest
      extends AbstractDifferenceServiceForTest<TestData> {
    TestDataDifferenceServiceForTest(String entityResourceKey) {
      super(entityResourceKey);
    }
  }

  private static class TestDataDifferenceServiceWithoutEntityResourceKeyForTest
      implements IDifferenceService<TestData> {

    @Override
    public IDifferenceFromReferenceGenerator<TestData> getMainDifferenceGenerator() {
      return null;
    }

    @Override
    public <HD extends AbstractHistoryDifference<HD, ?>> List<HD> toHistoryDifferences(
        Supplier2<HD> historyDifferenceSupplier, Difference<TestData> rootDifference) {
      return List.of();
    }
  }

  private static class OtherTestDataDifferenceServiceForTest
      extends AbstractDifferenceServiceForTest<TestData> {
    OtherTestDataDifferenceServiceForTest(String entityResourceKey) {
      super(entityResourceKey);
    }
  }

  private static class TestUserDifferenceServiceForTest
      extends AbstractDifferenceServiceForTest<TestUser> {
    TestUserDifferenceServiceForTest(String entityResourceKey) {
      super(entityResourceKey);
    }
  }

  @SuppressWarnings("rawtypes")
  private static class RawDifferenceServiceForTest extends AbstractDifferenceServiceForTest {
    RawDifferenceServiceForTest(String entityResourceKey) {
      super(entityResourceKey);
    }
  }

  private abstract static class ParentDataForTest extends GenericEntity<Long, ParentDataForTest> {
    private static final long serialVersionUID = 1L;

    private Long id;

    @Override
    public Long getId() {
      return id;
    }

    @Override
    public void setId(Long id) {
      this.id = id;
    }
  }

  private static class ChildDataForTest extends ParentDataForTest {
    private static final long serialVersionUID = 1L;
  }

  private static class ParentDataDifferenceServiceForTest
      extends AbstractDifferenceServiceForTest<ParentDataForTest> {
    ParentDataDifferenceServiceForTest(String entityResourceKey) {
      super(entityResourceKey);
    }
  }

  private static class ChildDataDifferenceServiceForTest
      extends AbstractDifferenceServiceForTest<ChildDataForTest> {
    ChildDataDifferenceServiceForTest(String entityResourceKey) {
      super(entityResourceKey);
    }
  }
}
