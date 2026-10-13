package test.core.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.iglooproject.spring.property.SpringSecurityPropertyIds.PASSWORD_RECOVERY_REQUEST_EXPIRATION_MINUTES;

import basicapp.back.business.common.model.EmailAddress;
import basicapp.back.business.user.model.User;
import basicapp.back.business.user.model.atomic.UserPasswordRecoveryRequestInitiator;
import basicapp.back.business.user.model.atomic.UserPasswordRecoveryRequestType;
import basicapp.back.business.user.model.atomic.UserType;
import basicapp.back.security.service.ISecurityManagementService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.iglooproject.jpa.exception.SecurityServiceException;
import org.iglooproject.jpa.exception.ServiceException;
import org.iglooproject.spring.property.service.IPropertyService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import test.core.AbstractBasicApplicationTestCase;
import test.core.config.BasicApplicationBackSpringBootTest;

@BasicApplicationBackSpringBootTest
class TestSecurityManagementServiceDatabase extends AbstractBasicApplicationTestCase {

  private final ISecurityManagementService securityManagementService;

  private final IPropertyService propertyService;

  @Autowired
  TestSecurityManagementServiceDatabase(
      ISecurityManagementService securityManagementService, IPropertyService propertyService) {
    this.securityManagementService = securityManagementService;
    this.propertyService = propertyService;
  }

  @Nested
  class TestResetPasswordAdmin {
    @Test
    void testResetPasswordAdmin_Ok() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.setPasswordHash("passwordHash");
              },
              true);

      securityManagementService.resetPasswordAdmin(user);

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNotBlank();
      assertThat(result.getPasswordRecoveryRequest().getCreationDate()).isNotNull();
      assertThat(result.getPasswordRecoveryRequest().getType())
          .isEqualTo(UserPasswordRecoveryRequestType.RESET);
      assertThat(result.getPasswordRecoveryRequest().getInitiator())
          .isEqualTo(UserPasswordRecoveryRequestInitiator.ADMIN);
    }

    @Test
    void testResetPasswordAdmin_UserNull() {
      assertThatCode(() -> securityManagementService.resetPasswordAdmin(null))
          .doesNotThrowAnyException();
    }

    @Test
    void testResetPasswordAdmin_UserDisabled() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(false);
                u.setPasswordHash("passwordHash");
              },
              true);

      securityManagementService.resetPasswordAdmin(user);

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNull();
      assertThat(result.getPasswordRecoveryRequest().getType()).isNull();
    }

    @Test
    void testResetPasswordAdmin_PasswordHashNull()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.setPasswordHash(null);
              },
              true);

      securityManagementService.resetPasswordAdmin(user);

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNotBlank();
      assertThat(result.getPasswordRecoveryRequest().getType())
          .isEqualTo(UserPasswordRecoveryRequestType.CREATION);
      assertThat(result.getPasswordRecoveryRequest().getInitiator())
          .isEqualTo(UserPasswordRecoveryRequestInitiator.ADMIN);
    }
  }

  @Nested
  class TestResetPasswordUser {
    @Test
    void testResetPasswordUser_Ok() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.setPasswordHash("passwordHash");
              },
              true);

      securityManagementService.resetPasswordUser(user.getEmailAddress());

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNotBlank();
      assertThat(result.getPasswordRecoveryRequest().getCreationDate()).isNotNull();
      assertThat(result.getPasswordRecoveryRequest().getType())
          .isEqualTo(UserPasswordRecoveryRequestType.RESET);
      assertThat(result.getPasswordRecoveryRequest().getInitiator())
          .isEqualTo(UserPasswordRecoveryRequestInitiator.USER);
    }

    @Test
    void testResetPasswordUser_EmailAddressUnknown() {
      assertThatCode(
              () ->
                  securityManagementService.resetPasswordUser(
                      new EmailAddress("unknown@kobalt.fr")))
          .doesNotThrowAnyException();
    }

    @Test
    void testResetPasswordUser_UserDisabled() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(false);
                u.setPasswordHash("passwordHash");
              },
              true);

      securityManagementService.resetPasswordUser(user.getEmailAddress());

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNull();
      assertThat(result.getPasswordRecoveryRequest().getType()).isNull();
    }

    @Test
    void testResetPasswordUser_PasswordHashNull()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.setPasswordHash(null);
              },
              true);

      securityManagementService.resetPasswordUser(user.getEmailAddress());

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNotBlank();
      assertThat(result.getPasswordRecoveryRequest().getType())
          .isEqualTo(UserPasswordRecoveryRequestType.CREATION);
      assertThat(result.getPasswordRecoveryRequest().getInitiator())
          .isEqualTo(UserPasswordRecoveryRequestInitiator.USER);
    }
  }

  @Nested
  class TestIsPasswordRecoveryRequestValid {
    @Test
    void testIsPasswordRecoveryRequestValid_Ok() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.RESET);
              },
              false);

      boolean result = securityManagementService.isPasswordRecoveryRequestValid(user, "token");

      assertThat(result).isTrue();
    }

    @Test
    void testIsPasswordRecoveryRequestValid_UserNull() {
      boolean result = securityManagementService.isPasswordRecoveryRequestValid(null, "token");

      assertThat(result).isFalse();
    }

    @Test
    void testIsPasswordRecoveryRequestValid_UserDisabled()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(false);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.RESET);
              },
              false);

      boolean result = securityManagementService.isPasswordRecoveryRequestValid(user, "token");

      assertThat(result).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsPasswordRecoveryRequestValid_TokenBlank(String token)
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.RESET);
              },
              false);

      boolean result = securityManagementService.isPasswordRecoveryRequestValid(user, token);

      assertThat(result).isFalse();
    }

    @Test
    void testIsPasswordRecoveryRequestValid_UserTokenNull()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken(null);
              },
              false);

      boolean result = securityManagementService.isPasswordRecoveryRequestValid(user, "token");

      assertThat(result).isFalse();
    }

    @Test
    void testIsPasswordRecoveryRequestValid_TokenDifferent()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.RESET);
              },
              false);

      boolean result = securityManagementService.isPasswordRecoveryRequestValid(user, "other");

      assertThat(result).isFalse();
    }

    @ParameterizedTest
    @EnumSource(UserPasswordRecoveryRequestType.class)
    void testIsPasswordRecoveryRequestValid_CreationDateExpired(
        UserPasswordRecoveryRequestType type) throws SecurityServiceException, ServiceException {
      Instant expiredCreationDate =
          Instant.now()
              .minus(
                  propertyService.get(PASSWORD_RECOVERY_REQUEST_EXPIRATION_MINUTES) + 1L,
                  ChronoUnit.MINUTES);
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(expiredCreationDate);
                u.getPasswordRecoveryRequest().setType(type);
              },
              false);

      boolean result = securityManagementService.isPasswordRecoveryRequestValid(user, "token");

      if (UserPasswordRecoveryRequestType.CREATION.equals(type)) {
        assertThat(result).isTrue();
      } else {
        assertThat(result).isFalse();
      }
    }
  }

  @Nested
  class TestUpdatePasswordUserFromRecoveryRequest {
    @Test
    void testUpdatePasswordUserFromRecoveryRequest_Ok()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordInformation().setLastUpdateDate(null);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.RESET);
                u.getPasswordRecoveryRequest()
                    .setInitiator(UserPasswordRecoveryRequestInitiator.USER);
              },
              true);

      securityManagementService.updatePasswordUserFromRecoveryRequest(user, "token", "newPassword");

      entityManagerReset();
      User result = userService.getById(user.getId());
      assertThat(securityManagementService.checkPassword(result, "newPassword")).isTrue();
      assertThat(result.getPasswordInformation().getLastUpdateDate()).isNotNull();
      assertThat(result.getPasswordInformation().getHistory()).contains(result.getPasswordHash());
      assertThat(result.getPasswordRecoveryRequest().getToken()).isNull();
      assertThat(result.getPasswordRecoveryRequest().getCreationDate()).isNull();
      assertThat(result.getPasswordRecoveryRequest().getType()).isNull();
      assertThat(result.getPasswordRecoveryRequest().getInitiator()).isNull();
    }

    @Test
    void testUpdatePasswordUserFromRecoveryRequest_TokenDifferent_IllegalStateException()
        throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.RESET);
                u.getPasswordRecoveryRequest()
                    .setInitiator(UserPasswordRecoveryRequestInitiator.USER);
              },
              true);

      assertThatIllegalStateException()
          .isThrownBy(
              () ->
                  securityManagementService.updatePasswordUserFromRecoveryRequest(
                      user, "other", "newPassword"));
    }
  }
}
