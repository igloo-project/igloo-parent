package basicapp.back.security.service.controller;

import basicapp.back.business.common.model.EmailAddress;
import basicapp.back.business.user.model.User;
import basicapp.back.business.user.model.atomic.UserType;
import basicapp.back.security.model.SecurityOptions;
import basicapp.back.security.service.ISecurityManagementService;
import org.iglooproject.jpa.exception.SecurityServiceException;
import org.iglooproject.jpa.exception.ServiceException;
import org.springframework.stereotype.Service;

@Service
public class SecurityManagerControllerService implements ISecurityManagementControllerService {

  private final ISecurityManagementService securityManagementService;

  public SecurityManagerControllerService(ISecurityManagementService securityManagementService) {
    this.securityManagementService = securityManagementService;
  }

  @Override
  public void updatePasswordUser(User user, String password)
      throws ServiceException, SecurityServiceException {
    securityManagementService.updatePasswordUser(user, password);
  }

  @Override
  public void resetPasswordAdmin(User user) throws ServiceException, SecurityServiceException {
    securityManagementService.resetPasswordAdmin(user);
  }

  @Override
  public void resetPasswordUser(EmailAddress emailAddress)
      throws SecurityServiceException, ServiceException {
    securityManagementService.resetPasswordUser(emailAddress);
  }

  @Override
  public boolean isPasswordRecoveryRequestValid(User user, String token) {
    return securityManagementService.isPasswordRecoveryRequestValid(user, token);
  }

  @Override
  public void updatePasswordUserFromRecoveryRequest(User user, String token, String password)
      throws ServiceException, SecurityServiceException {
    securityManagementService.updatePasswordUserFromRecoveryRequest(user, token, password);
  }

  @Override
  public boolean checkPassword(User user, String password) {
    return securityManagementService.checkPassword(user, password);
  }

  @Override
  public boolean isPasswordExpired(User user) {
    return securityManagementService.isPasswordExpired(user);
  }

  @Override
  public void onSignIn(User user) {
    securityManagementService.onSignIn(user);
  }

  @Override
  public void onSignInFail(String username) {
    securityManagementService.onSignInFail(username);
  }

  @Override
  public SecurityOptions getSecurityOptions(UserType userType) {
    return securityManagementService.getSecurityOptions(userType);
  }

  @Override
  public SecurityOptions getSecurityOptions(User user) {
    return securityManagementService.getSecurityOptions(user);
  }
}
