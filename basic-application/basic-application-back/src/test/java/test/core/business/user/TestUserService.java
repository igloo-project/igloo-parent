package test.core.business.user;

import static basicapp.back.security.model.BasicApplicationPermissionConstants.GLOBAL_REFERENCE_DATA_READ;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.GLOBAL_REFERENCE_DATA_WRITE;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.GLOBAL_ROLE_READ;
import static basicapp.back.security.model.BasicApplicationPermissionConstants.GLOBAL_ROLE_WRITE;

import basicapp.back.business.role.model.Role;
import basicapp.back.business.user.model.User;
import basicapp.back.business.user.model.atomic.UserPasswordRecoveryRequestInitiator;
import basicapp.back.business.user.model.atomic.UserPasswordRecoveryRequestType;
import basicapp.back.business.user.model.atomic.UserType;
import basicapp.back.business.user.service.controller.IUserControllerService;
import com.google.common.collect.ImmutableSortedSet;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.assertj.core.api.Assertions;
import org.assertj.core.util.DateUtil;
import org.iglooproject.jpa.exception.SecurityServiceException;
import org.iglooproject.jpa.exception.ServiceException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.jdbc.Sql;
import test.core.AbstractBasicApplicationTestCase;
import test.core.config.BasicApplicationBackSpringBootTest;

@BasicApplicationBackSpringBootTest
class TestUserService extends AbstractBasicApplicationTestCase {

  @Autowired private IUserControllerService userControllerService;

  @Nested
  class saveUser {
    @WithUserDetails(value = ADMIN_USERNAME, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testSaveTechnicalUser() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setUsername("test");
                u.setFirstName("firstname");
                u.setLastName("lastname");
                u.setType(UserType.TECHNICAL);
                u.setPasswordHash(null);
              },
              false);

      userControllerService.saveUserAdmin(user);
      entityManagerReset();
      User userBdd = userService.getById(user.getId());
      Assertions.assertThat(userBdd.getUsername()).isEqualTo("test");
      Assertions.assertThat(userBdd.getFirstName()).isEqualTo("firstname");
      Assertions.assertThat(userBdd.getLastName()).isEqualTo("lastname");
      Assertions.assertThat(userBdd.getType()).isEqualTo(UserType.TECHNICAL);
      Assertions.assertThat(userBdd.getPasswordHash()).isNull();
      Assertions.assertThat(userBdd.isEnabled()).isTrue();
      Assertions.assertThat(userBdd.getLocale()).isEqualTo(Locale.FRENCH);
      Assertions.assertThat(new Date()).isInSameDayAs(userBdd.getCreation().getDate());
      Assertions.assertThat(new Date()).isInSameDayAs(userBdd.getModification().getDate());
      Assertions.assertThat(userBdd.getPasswordInformation().getLastUpdateDate()).isNull();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getToken()).isNotBlank();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getType())
          .isEqualTo(UserPasswordRecoveryRequestType.CREATION);
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getInitiator())
          .isEqualTo(UserPasswordRecoveryRequestInitiator.ADMIN);
      Assertions.assertThat(new Date())
          .isInSameDayAs(userBdd.getPasswordRecoveryRequest().getCreationDate());
    }

    @WithUserDetails(
        value = BASIC_USERNAME_WITH_PERMISSIONS,
        setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testSaveBasicUser() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setUsername("test");
                u.setFirstName("firstname");
                u.setLastName("lastname");
                u.setType(UserType.BASIC);
                u.setPasswordHash(null);
              },
              false);

      userControllerService.saveUserAdmin(user);
      entityManagerReset();
      User userBdd = userService.getById(user.getId());
      Assertions.assertThat(userBdd.getUsername()).isEqualTo("test");
      Assertions.assertThat(userBdd.getFirstName()).isEqualTo("firstname");
      Assertions.assertThat(userBdd.getLastName()).isEqualTo("lastname");
      Assertions.assertThat(userBdd.getType()).isEqualTo(UserType.BASIC);
      Assertions.assertThat(userBdd.getPasswordHash()).isNull();
      Assertions.assertThat(userBdd.isEnabled()).isTrue();
      Assertions.assertThat(userBdd.getLocale()).isEqualTo(Locale.FRENCH);
      Assertions.assertThat(new Date()).isInSameDayAs(userBdd.getCreation().getDate());
      Assertions.assertThat(new Date()).isInSameDayAs(userBdd.getModification().getDate());
      Assertions.assertThat(userBdd.getPasswordInformation().getLastUpdateDate()).isNull();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getToken()).isNotBlank();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getType())
          .isEqualTo(UserPasswordRecoveryRequestType.CREATION);
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getInitiator())
          .isEqualTo(UserPasswordRecoveryRequestInitiator.ADMIN);
      Assertions.assertThat(new Date())
          .isInSameDayAs(userBdd.getPasswordRecoveryRequest().getCreationDate());
    }

    @WithUserDetails(value = ADMIN_USERNAME, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Sql(scripts = {"/scripts/user-test.sql"})
    @Test
    void testUpdateUser() throws SecurityServiceException, ServiceException {
      entityManagerReset();
      User user = userService.getById(-4L);
      user.setFirstName("updatedFirstname");
      user.setLastName("updatedFirstname");
      userControllerService.saveUserAdmin(user);
      entityManagerReset();
      User userBdd = userService.getById(user.getId());
      Assertions.assertThat(userBdd.getUsername()).isEqualTo("test");
      Assertions.assertThat(userBdd.getFirstName()).isEqualTo("updatedFirstname");
      Assertions.assertThat(userBdd.getLastName()).isEqualTo("updatedFirstname");
      Assertions.assertThat(userBdd.getType()).isEqualTo(UserType.TECHNICAL);
      Assertions.assertThat(userBdd.getPasswordHash()).startsWith("{bcrypt}");
      Assertions.assertThat(userBdd.isEnabled()).isTrue();
      Assertions.assertThat(userBdd.getLocale()).isEqualTo(Locale.FRENCH);
      Assertions.assertThat(DateUtil.parse("2024-01-01"))
          .isInSameDayAs(userBdd.getCreation().getDate());
      Assertions.assertThat(new Date()).isInSameDayAs(userBdd.getModification().getDate());
    }

    @WithUserDetails(
        value = BASIC_USERNAME_WITH_PERMISSIONS,
        setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testSaveTechnicalUser_userBasicAuthenticate_throwAuthorizationDeniedException()
        throws SecurityServiceException, ServiceException {
      User user = entityDatabaseHelper.createUser(u -> u.setType(UserType.TECHNICAL), false);

      Assertions.assertThatThrownBy(() -> userControllerService.saveUserAdmin(user))
          .isInstanceOf(AuthorizationDeniedException.class);
    }

    @WithUserDetails(value = ADMIN_USERNAME, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testSaveBasicUser_adminUserAuthenticate_doesNotThrowException()
        throws SecurityServiceException, ServiceException {
      User user = entityDatabaseHelper.createUser(u -> u.setType(UserType.BASIC), false);

      Assertions.assertThatCode(() -> userControllerService.saveUserAdmin(user))
          .doesNotThrowAnyException();
    }

    @WithUserDetails(
        value = BASIC_USERNAME_WITHOUT_PERMISSIONS,
        setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testSaveBasicUser_userWithoutPermissionsAuthenticate_throwAuthorizationDeniedException()
        throws SecurityServiceException, ServiceException {
      User user = entityDatabaseHelper.createUser(u -> u.setType(UserType.BASIC), false);

      Assertions.assertThatThrownBy(() -> userControllerService.saveUserAdmin(user))
          .isInstanceOf(AuthorizationDeniedException.class);
    }

    @WithUserDetails(value = ADMIN_USERNAME, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testSaveUserAdmin_UserDisabled() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(false);
                u.setPasswordHash(null);
              },
              false);

      userControllerService.saveUserAdmin(user);

      entityManagerReset();
      User userBdd = userService.getById(user.getId());
      Assertions.assertThat(userBdd.isEnabled()).isFalse();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getToken()).isNull();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getType()).isNull();
    }
  }

  @Nested
  class TestDisableAdmin {
    @WithUserDetails(value = ADMIN_USERNAME, setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @Test
    void testDisableAdmin_Ok() throws SecurityServiceException, ServiceException {
      User user =
          entityDatabaseHelper.createUser(
              u -> {
                u.setType(UserType.BASIC);
                u.setEnabled(true);
                u.getPasswordRecoveryRequest().setToken("token");
                u.getPasswordRecoveryRequest().setCreationDate(Instant.now());
                u.getPasswordRecoveryRequest().setType(UserPasswordRecoveryRequestType.CREATION);
                u.getPasswordRecoveryRequest()
                    .setInitiator(UserPasswordRecoveryRequestInitiator.ADMIN);
              },
              true);

      userControllerService.disableAdmin(user);

      entityManagerReset();
      User userBdd = userService.getById(user.getId());
      Assertions.assertThat(userBdd.isEnabled()).isFalse();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getToken()).isNull();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getCreationDate()).isNull();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getType()).isNull();
      Assertions.assertThat(userBdd.getPasswordRecoveryRequest().getInitiator()).isNull();
    }
  }

  @Test
  void testListUser() throws ServiceException, SecurityServiceException {
    Role role1 =
        entityDatabaseHelper.createRole(
            r ->
                r.setPermissions(
                    ImmutableSortedSet.of(GLOBAL_REFERENCE_DATA_READ, GLOBAL_REFERENCE_DATA_WRITE)),
            true);

    Role role2 =
        entityDatabaseHelper.createRole(
            r -> r.setPermissions(ImmutableSortedSet.of(GLOBAL_ROLE_WRITE, GLOBAL_ROLE_READ)),
            true);

    User user =
        entityDatabaseHelper.createUser(
            u -> {
              u.setUsername("test");
              u.setFirstName("firstname");
              u.setLastName("lastname");
              u.setType(UserType.BASIC);
              u.setRoles(ImmutableSortedSet.of(role1, role2));
            },
            true);

    entityManagerReset();
    List<User> userList = userService.list();

    Assertions.assertThat(userList).size().isEqualTo(4);
    User userBdd = userService.getById(user.getId());
    Assertions.assertThat(userBdd.getUsername()).isEqualTo("test");
    Assertions.assertThat(userBdd.getFirstName()).isEqualTo("firstname");
    Assertions.assertThat(userBdd.getLastName()).isEqualTo("lastname");
    Assertions.assertThat(userBdd.getType()).isEqualTo(UserType.BASIC);
    Assertions.assertThat(userBdd.getRoles()).containsExactlyInAnyOrder(role1, role2);
  }
}
