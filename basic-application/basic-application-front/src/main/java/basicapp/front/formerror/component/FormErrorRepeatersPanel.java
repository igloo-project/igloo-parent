package basicapp.front.formerror.component;

import igloo.wicket.feedback.FeedbackUtils;
import java.util.List;
import java.util.stream.IntStream;
import org.apache.wicket.ajax.AjaxRequestTarget;
import org.apache.wicket.markup.html.form.Form;
import org.apache.wicket.markup.html.form.TextField;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.markup.repeater.Item;
import org.apache.wicket.markup.repeater.ReuseIfModelsEqualStrategy;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;
import org.iglooproject.wicket.more.markup.repeater.collection.CollectionView;

public class FormErrorRepeatersPanel extends Panel {

  private static final long serialVersionUID = 1L;

  private final IModel<Integer> sizeModel = Model.of(3);

  public FormErrorRepeatersPanel(String id) {
    super(id);

    IModel<List<Integer>> rowsModel =
        () -> IntStream.rangeClosed(1, sizeModel.getObject()).boxed().toList();

    add(
        new Form<Void>("form")
            .add(
                new CollectionView<>("reused", rowsModel, Model::of) {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void populateItem(Item<Integer> item) {
                    item.add(
                        new TextField<>("text", Model.of(""))
                            .setLabel(Model.of("Ligne " + item.getModelObject()))
                            .setRequired(true));
                  }
                }.setItemReuseStrategy(ReuseIfModelsEqualStrategy.getInstance()),
                new CollectionView<>("recreated", rowsModel, Model::of) {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void populateItem(Item<Integer> item) {
                    item.add(
                        new TextField<>("text", Model.of(""))
                            .setLabel(Model.of("Ligne " + item.getModelObject()))
                            .setRequired(true));
                  }
                },
                new ListView<>("listView", rowsModel) {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void populateItem(ListItem<Integer> item) {
                    item.add(
                        new TextField<>("text", Model.of(""))
                            .setLabel(Model.of("Ligne " + item.getModelObject()))
                            .setRequired(true));
                  }
                }.setReuseItems(true),
                new FormErrorAjaxButton("add") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onSubmit(AjaxRequestTarget target) {
                    sizeModel.setObject(sizeModel.getObject() + 1);
                    target.add(getForm());
                  }
                }.setDefaultFormProcessing(false),
                new FormErrorAjaxButton("remove") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onSubmit(AjaxRequestTarget target) {
                    sizeModel.setObject(Math.max(1, sizeModel.getObject() - 1));
                    target.add(getForm());
                  }
                }.setDefaultFormProcessing(false),
                new FormErrorAjaxButton("ajaxSubmitWithRefresh") {
                  private static final long serialVersionUID = 1L;

                  @Override
                  protected void onError(AjaxRequestTarget target) {
                    target.add(getForm());
                    FeedbackUtils.refreshFeedback(target, getPage());
                  }
                },
                new FormErrorAjaxButton("ajaxSubmit"))
            .setOutputMarkupId(true));
  }
}
