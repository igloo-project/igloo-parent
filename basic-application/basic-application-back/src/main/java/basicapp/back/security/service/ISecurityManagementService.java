package basicapp.back.security.service;

import basicapp.back.business.common.model.EmailAddress;
import basicapp.back.business.user.model.User;
import basicapp.back.business.user.model.atomic.UserType;
import basicapp.back.security.model.SecurityOptions;
import org.iglooproject.jpa.business.generic.service.ITransactionalAspectAwareService;
import org.iglooproject.jpa.exception.SecurityServiceException;
import org.iglooproject.jpa.exception.ServiceException;

public interface ISecurityManagementService extends ITransactionalAspectAwareService {

  void updatePasswordUser(User user, String password)
      throws ServiceException, SecurityServiceException;

  void resetPasswordAdmin(User user) throws ServiceException, SecurityServiceException;

  void resetPasswordUser(EmailAddress emailAddress)
      throws SecurityServiceException, ServiceException;

  void setPassword(User user, String password) throws ServiceException, SecurityServiceException;

  boolean hasPassword(User user);

  boolean checkPassword(User user, String password);

  boolean isPasswordExpired(User user);

  boolean isPasswordRecoveryRequestValid(User user, String token);

  boolean isPasswordRecoveryRequestExpired(User user);

  void updatePasswordUserFromRecoveryRequest(User user, String token, String password)
      throws ServiceException, SecurityServiceException;

  void onSignIn(User user);

  void onSignInFail(String username);

  SecurityOptions getSecurityOptions(UserType userType);

  SecurityOptions getSecurityOptions(User user);
}
