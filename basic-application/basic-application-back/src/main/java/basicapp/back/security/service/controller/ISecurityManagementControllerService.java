package basicapp.back.security.service.controller;

import static basicapp.back.security.model.BasicApplicationSecurityExpressionConstants.USER_RESET_PASSWORD_ADMIN;
import static basicapp.back.security.model.BasicApplicationSecurityExpressionConstants.USER_UPDATE_PASSWORD_USER;

import basicapp.back.business.common.model.EmailAddress;
import basicapp.back.business.user.model.User;
import basicapp.back.business.user.model.atomic.UserType;
import basicapp.back.security.model.SecurityOptions;
import org.iglooproject.commons.util.security.PermissionObject;
import org.iglooproject.jpa.exception.SecurityServiceException;
import org.iglooproject.jpa.exception.ServiceException;
import org.springframework.security.access.prepost.PreAuthorize;

public interface ISecurityManagementControllerService {

  @PreAuthorize(USER_UPDATE_PASSWORD_USER)
  void updatePasswordUser(@PermissionObject User user, String password)
      throws ServiceException, SecurityServiceException;

  @PreAuthorize(USER_RESET_PASSWORD_ADMIN)
  void resetPasswordAdmin(@PermissionObject User user)
      throws ServiceException, SecurityServiceException;

  void resetPasswordUser(EmailAddress emailAddress)
      throws SecurityServiceException, ServiceException;

  boolean isPasswordRecoveryRequestValid(User user, String token);

  void updatePasswordUserFromRecoveryRequest(User user, String token, String password)
      throws ServiceException, SecurityServiceException;

  @PreAuthorize(USER_UPDATE_PASSWORD_USER)
  boolean checkPassword(@PermissionObject User user, String password);

  boolean isPasswordExpired(User user);

  void onSignIn(User user);

  void onSignInFail(String username);

  SecurityOptions getSecurityOptions(UserType userType);

  SecurityOptions getSecurityOptions(User user);
}
