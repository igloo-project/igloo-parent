package basicapp.back.security.service.permission;

import static basicapp.back.security.model.BasicApplicationPermissionConstants.GLOBAL_USER_READ;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.GLOBAL_USER_WRITE;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_ANNONCEMENT_CLOSE_USER;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_ANNONCEMENT_OPEN_USER;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_DISABLE_ADMIN;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_ENABLE_ADMIN;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_READ_ADMIN;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_RESET_PASSWORD_ADMIN;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_UPDATE_PASSWORD_USER;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_UPDATE_ROLES_ADMIN;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.USER_WRITE_ADMIN;
import static org.iglooproject.jpa.security.business.authority.util.CoreAuthorityConstants.ROLE_ADMIN;

import basicapp.back.business.user.model.User;
import basicapp.back.business.user.predicate.UserPredicates;
import basicapp.back.security.service.ISecurityManagementService;
import com.google.common.annotations.VisibleForTesting;
import java.util.Objects;
import org.springframework.security.acls.model.Permission;
import org.springframework.stereotype.Service;

@Service
public class UserPermissionEvaluatorImpl extends AbstractGenericPermissionEvaluator<User>
    implements IUserPermissionEvaluator {

  private final ISecurityManagementService securityManagementService;

  public UserPermissionEvaluatorImpl(ISecurityManagementService securityManagementService) {
    this.securityManagementService = securityManagementService;
  }

  @Override
  public boolean hasPermission(User user, User targetUser, Permission permission) {
    // Admin
    if (is(permission, USER_READ_ADMIN)) {
      return canReadAdmin(user, targetUser);
    } else if (is(permission, USER_WRITE_ADMIN)) {
      return canWriteAdmin(user, targetUser);
    } else if (is(permission, USER_UPDATE_ROLES_ADMIN)) {
      return canUpdateRolesAdmin(user, targetUser);
    } else if (is(permission, USER_ENABLE_ADMIN)) {
      return canEnableAdmin(user, targetUser);
    } else if (is(permission, USER_DISABLE_ADMIN)) {
      return canDisableAdmin(user, targetUser);
    } else if (is(permission, USER_RESET_PASSWORD_ADMIN)) {
      return canResetPasswordAdmin(user, targetUser);
    }

    // User
    if (is(permission, USER_UPDATE_PASSWORD_USER)) {
      return canUpdatePasswordUser(user, targetUser);
    } else if (is(permission, USER_ANNONCEMENT_OPEN_USER)) {
      return canOpenAnnouncementUser(user, targetUser);
    } else if (is(permission, USER_ANNONCEMENT_CLOSE_USER)) {
      return canCloseAnnouncementUser(user, targetUser);
    }

    return false;
  }

  // Admin

  @VisibleForTesting
  public boolean canReadAdmin(User user, User targetUser) {
    if (UserPredicates.basic().apply(targetUser)) {
      return hasPermission(user, GLOBAL_USER_READ);
    } else if (UserPredicates.technical().apply(targetUser)) {
      return hasRole(user, ROLE_ADMIN);
    }
    return false;
  }

  @VisibleForTesting
  public boolean canWriteAdmin(User user, User targetUser) {
    if (UserPredicates.basic().apply(targetUser)) {
      return hasPermission(user, GLOBAL_USER_WRITE);
    } else if (UserPredicates.technical().apply(targetUser)) {
      return hasRole(user, ROLE_ADMIN);
    }
    return false;
  }

  @VisibleForTesting
  public boolean canUpdateRolesAdmin(User user, User targetUser) {
    return canWriteAdmin(user, targetUser) && hasRole(user, ROLE_ADMIN);
  }

  @VisibleForTesting
  public boolean canEnableAdmin(User user, User targetUser) {
    return !targetUser.isEnabled() && canWriteAdmin(user, targetUser);
  }

  @VisibleForTesting
  public boolean canDisableAdmin(User user, User targetUser) {
    return !Objects.equals(user, targetUser)
        && targetUser.isEnabled()
        && canWriteAdmin(user, targetUser);
  }

  @VisibleForTesting
  public boolean canResetPasswordAdmin(User user, User targetUser) {
    return canWriteAdmin(user, targetUser)
        && targetUser.isEnabled()
        && targetUser.isNotificationEnabled()
        && securityManagementService
            .getSecurityOptions(targetUser)
            .isPasswordAdminRecoveryEnabled();
  }

  // User

  @VisibleForTesting
  public boolean canUpdatePasswordUser(User user, User targetUser) {
    return Objects.equals(user, targetUser);
  }

  @VisibleForTesting
  public boolean canOpenAnnouncementUser(User user, User targetUser) {
    return Objects.equals(user, targetUser);
  }

  @VisibleForTesting
  public boolean canCloseAnnouncementUser(User user, User targetUser) {
    return Objects.equals(user, targetUser);
  }
}
