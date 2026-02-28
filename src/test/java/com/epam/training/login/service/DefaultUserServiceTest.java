package com.epam.training.login.service;

import com.epam.training.login.data.UserStore;
import com.epam.training.login.domain.Address;
import com.epam.training.login.domain.LoginResult;
import com.epam.training.login.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultUserServiceTest {

    @Mock
    private UserStore userStore;

    @InjectMocks
    private DefaultUserService userService;

    private User createUser(String login, String password, boolean locked) {
        User user = new User();
        user.setLoginName(login);
        user.setPassword(password);
        user.setLocked(locked);
        Address address = new Address();
        address.setCity("Bishkek");
        user.setAddress(address);
        return user;
    }

    // 1) successful login
    @Test
    void test_successfulLogin() throws UserLockedException{
        User user = createUser("adam", "passwd", false);

        when(userStore.getUserByLoginName("adam")).thenReturn(user);
        LoginResult result = userService.login("adam", "passwd");

        assertEquals(LoginResult.SUCCESS, result);
    }

    @Test
    void test_loginWithLockedUserThrowsException(){
        User lockedUser = createUser("adam", "passed", true);

        when(userStore.getUserByLoginName("adam")).thenReturn(lockedUser);

        assertThrows(UserLockedException.class, () -> userService.login("adam", "passed"));

    }

    @Test
    void test_unlockedUserWithWrongPassword(){
        User user = createUser("adam", "passed", false);

        when(userStore.getUserByLoginName("adam")).thenReturn(user);

        LoginResult result = userService.login("adam", "wrong");

        assertEquals(LoginResult.UNSUCCESSFUL, result);


    }

    @Test
    void test_UserLockedBecauseOfUnsuccessfulLoginAttempt(){
        User user = createUser("adam", "secret_adam", false);
        when(userStore.getUserByLoginName("adam")).thenReturn(user);
        when(userStore.getFailedLoginCounter("adam")).thenReturn(2);

        assertThrows(UserLockedException.class, () -> userService.login("adam", "wrong"));
    }


    @Test
    void login_nonExistingUser_unsuccessful() throws UserLockedException {
        when(userStore.getUserByLoginName("unknown")).thenReturn(null);

        LoginResult result = userService.login("unknown", "pwd");

        assertEquals(LoginResult.UNSUCCESSFUL, result);
    }

    @Test
    void getAddress_afterSuccessfulLogin_returnsAddress() throws UserLockedException {
        User user = createUser("adam", "secret_adam", false);
        when(userStore.getUserByLoginName("adam")).thenReturn(user);

        LoginResult result = userService.login("adam", "secret_adam");
        assertEquals(LoginResult.SUCCESS, result);

        Address address = userService.getLoggedInUserAddress();
        assertNotNull(address);
    }
}
