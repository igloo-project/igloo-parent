package basicapp.back.business.user.service.business;

import basicapp.back.business.common.model.EmailAddress;
import basicapp.back.business.user.model.User;
import java.util.Locale;
import org.iglooproject.jpa.business.generic.service.IGenericEntityService;
import org.iglooproject.jpa.exception.SecurityServiceException;
import org.iglooproject.jpa.exception.ServiceException;
import org.iglooproject.jpa.security.business.user.service.ICoreUserSecurityService;

public interface IUserService
    extends ICoreUserSecurityService<User>, IGenericEntityService<Long, User> {

  void saveUserAdmin(User user) throws SecurityServiceException, ServiceException;

  void updateRolesAdmin(User user) throws SecurityServiceException, ServiceException;

  void enableAdmin(User user) throws ServiceException, SecurityServiceException;

  void disableAdmin(User user) throws ServiceException, SecurityServiceException;

  void updateLastLoginDate(User user) throws ServiceException, SecurityServiceException;

  void updateLocale(User user, Locale locale) throws ServiceException, SecurityServiceException;

  void openAnnouncement(User user) throws ServiceException, SecurityServiceException;

  void closeAnnouncement(User user) throws ServiceException, SecurityServiceException;

  User getByEmailAddressCaseInsensitive(EmailAddress emailAddress);

  User getAuthenticatedUser();
}
