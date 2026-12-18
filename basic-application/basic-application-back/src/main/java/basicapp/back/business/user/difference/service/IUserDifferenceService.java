package basicapp.back.business.user.difference.service;

import basicapp.back.business.user.model.User;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceEntityResourceKeyProvider;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceService;

public interface IUserDifferenceService
    extends IDifferenceService<User>, IDifferenceEntityResourceKeyProvider {}
