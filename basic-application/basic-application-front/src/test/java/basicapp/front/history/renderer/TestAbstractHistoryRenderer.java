package basicapp.front.history.renderer;

import static org.assertj.core.api.Assertions.assertThat;

import basicapp.back.business.history.model.HistoryDifference;
import basicapp.back.business.history.model.HistoryLog;
import basicapp.back.business.history.model.atomic.HistoryLogEventType;
import basicapp.back.business.role.model.Role;
import java.time.Instant;
import org.iglooproject.jpa.business.generic.model.GenericEntity;
import org.iglooproject.jpa.business.generic.model.GenericEntityReference;
import org.iglooproject.jpa.more.business.history.annotation.HistoryResourceKey;
import org.iglooproject.jpa.more.business.history.model.embeddable.HistoryValue;
import org.junit.jupiter.api.Test;

class TestAbstractHistoryRenderer {

  @Test
  void testGetEntityResourceKeyPart_Ok() {
    HistoryDifference difference = new HistoryDifference();
    difference.setParentLog(
        new HistoryLog(
            Instant.now(),
            HistoryLogEventType.UPDATE,
            new HistoryValue("role", new GenericEntityReference<>(Role.class, 1L))));

    String result = AbstractHistoryRenderer.getEntityResourceKeyPart(difference);

    assertThat(result).isEqualTo(".role");
  }

  @Test
  void testGetEntityResourceKeyPart_RootLogNull() {
    HistoryDifference difference = new HistoryDifference();

    String result = AbstractHistoryRenderer.getEntityResourceKeyPart(difference);

    assertThat(result).isEmpty();
  }

  @Test
  void testGetEntityResourceKeyPart_ReferenceNull() {
    HistoryDifference difference = new HistoryDifference();
    difference.setParentLog(
        new HistoryLog(Instant.now(), HistoryLogEventType.UPDATE, new HistoryValue("label")));

    String result = AbstractHistoryRenderer.getEntityResourceKeyPart(difference);

    assertThat(result).isEmpty();
  }

  @Test
  void testGetEntityResourceKeyPart_HistoryResourceKey() {
    HistoryDifference difference = new HistoryDifference();
    difference.setParentLog(
        new HistoryLog(
            Instant.now(),
            HistoryLogEventType.UPDATE,
            new HistoryValue(
                "annotated", new GenericEntityReference<>(AnnotatedEntity.class, 1L))));

    String result = AbstractHistoryRenderer.getEntityResourceKeyPart(difference);

    assertThat(result).isEqualTo(".annotated.entity");
  }

  @HistoryResourceKey("annotated.entity")
  static class AnnotatedEntity extends GenericEntity<Long, AnnotatedEntity> {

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
}
