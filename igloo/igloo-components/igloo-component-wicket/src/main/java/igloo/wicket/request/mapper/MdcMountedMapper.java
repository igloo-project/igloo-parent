package igloo.wicket.request.mapper;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.wicket.core.request.mapper.MountedMapper;
import org.apache.wicket.request.IRequestHandler;
import org.apache.wicket.request.Request;
import org.apache.wicket.request.component.IRequestablePage;
import org.apache.wicket.request.mapper.parameter.IPageParametersEncoder;
import org.iglooproject.functional.Supplier2;
import org.slf4j.MDC;

/** Puts the normalized mount path (e.g. <code>/user/{id}</code>) in the {@link MDC}. */
public class MdcMountedMapper extends MountedMapper {

  public static final String MDC_URL_NORMALIZE_KEY = "ow-url-normalize";

  public MdcMountedMapper(
      String mountPath,
      Class<? extends IRequestablePage> pageClass,
      IPageParametersEncoder pageParametersEncoder) {
    super(mountPath, pageClass, pageParametersEncoder);
  }

  public MdcMountedMapper(String mountPath, Class<? extends IRequestablePage> pageClass) {
    super(mountPath, pageClass);
  }

  public MdcMountedMapper(
      String mountPath,
      Supplier2<Class<? extends IRequestablePage>> pageClassProvider,
      IPageParametersEncoder pageParametersEncoder) {
    super(mountPath, pageClassProvider, pageParametersEncoder);
  }

  public MdcMountedMapper(
      String mountPath, Supplier2<Class<? extends IRequestablePage>> pageClassProvider) {
    super(mountPath, pageClassProvider);
  }

  /** Puts the normalized mount path in the {@link MDC} when this mapper handles the request. */
  @Override
  public IRequestHandler mapRequest(Request request) {
    IRequestHandler handler = super.mapRequest(request);
    if (handler != null) {
      MDC.put(
          MDC_URL_NORMALIZE_KEY,
          Arrays.stream(mountSegments)
              .map(segment ->
                  Optional.ofNullable(getPlaceholder(segment))
                      .or(() -> Optional.ofNullable(getOptionalPlaceholder(segment)))
                      .map("{%s}"::formatted)
                      .orElse(segment))
              .collect(Collectors.joining("/", "/", "")));
    }
    return handler;
  }
}
