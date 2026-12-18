package test.business.service;

import org.iglooproject.jpa.more.business.difference.service.IDifferenceEntityResourceKeyProvider;
import org.iglooproject.jpa.more.business.difference.service.IDifferenceService;
import test.business.model.TestData;

public interface ITestDataDifferenceService
    extends IDifferenceService<TestData>, IDifferenceEntityResourceKeyProvider {}
