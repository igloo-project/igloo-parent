package basicapp.back.security.model;

import static org.iglooproject.commons.util.security.PermissionObject.DEFAULT_PERMISSION_OBJECT_NAME;

public final class BasicApplicationSecurityExpressionConstants {

  public static final String USER_WRITE_ADMIN =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_WRITE_ADMIN
          + "')";

  public static final String USER_UPDATE_ROLES_ADMIN =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_UPDATE_ROLES_ADMIN
          + "')";

  public static final String USER_ENABLE_ADMIN =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_ENABLE_ADMIN
          + "')";

  public static final String USER_DISABLE_ADMIN =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_DISABLE_ADMIN
          + "')";

  public static final String USER_RESET_PASSWORD_ADMIN =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_RESET_PASSWORD_ADMIN
          + "')";

  public static final String USER_UPDATE_PASSWORD_USER =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_UPDATE_PASSWORD_USER
          + "')";

  public static final String USER_ANNONCEMENT_OPEN_USER =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_ANNONCEMENT_OPEN_USER
          + "')";

  public static final String USER_ANNONCEMENT_CLOSE_USER =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.USER_ANNONCEMENT_CLOSE_USER
          + "')";

  public static final String ROLE_WRITE =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.ROLE_WRITE
          + "')";

  public static final String ANNOUNCEMENT_WRITE =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.ANNOUNCEMENT_WRITE
          + "')";
  public static final String ANNOUNCEMENT_REMOVE =
      "hasPermission(#"
          + DEFAULT_PERMISSION_OBJECT_NAME
          + ", '"
          + BasicApplicationPermissionConstants.ANNOUNCEMENT_REMOVE
          + "')";

  private BasicApplicationSecurityExpressionConstants() {}
}
