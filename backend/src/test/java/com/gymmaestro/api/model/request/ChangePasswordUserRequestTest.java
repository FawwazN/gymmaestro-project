package com.gymmaestro.api.model.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChangePasswordUserRequestTest {

    @Test
    void testConstructorAndGetterSetter() {
        ChangePasswordUserRequest changePasswordRequest = new ChangePasswordUserRequest("user123", "oldPass123", "newPass456", "newPass456");

        assertEquals("user123", changePasswordRequest.getId_user());
        assertEquals("oldPass123", changePasswordRequest.getOldPassword());
        assertEquals("newPass456", changePasswordRequest.getNewPassword());
        assertEquals("newPass456", changePasswordRequest.getConfirmNewPassword());

        changePasswordRequest.setId_user("user456");
        changePasswordRequest.setOldPassword("oldPass456");
        changePasswordRequest.setNewPassword("newPass789");
        changePasswordRequest.setConfirmNewPassword("newPass789");

        assertEquals("user456", changePasswordRequest.getId_user());
        assertEquals("oldPass456", changePasswordRequest.getOldPassword());
        assertEquals("newPass789", changePasswordRequest.getNewPassword());
        assertEquals("newPass789", changePasswordRequest.getConfirmNewPassword());
    }

    @Test
    void testBuilder() {
        ChangePasswordUserRequest changePasswordRequest = ChangePasswordUserRequest.builder()
                .id_user("user123")
                .oldPassword("oldPass123")
                .newPassword("newPass456")
                .confirmNewPassword("newPass456")
                .build();

        assertEquals("user123", changePasswordRequest.getId_user());
        assertEquals("oldPass123", changePasswordRequest.getOldPassword());
        assertEquals("newPass456", changePasswordRequest.getNewPassword());
        assertEquals("newPass456", changePasswordRequest.getConfirmNewPassword());
    }

    @Test
    void testEqualsAndHashCode() {
        ChangePasswordUserRequest changePasswordRequest1 = ChangePasswordUserRequest.builder()
                .id_user("user123")
                .oldPassword("oldPass123")
                .newPassword("newPass456")
                .confirmNewPassword("newPass456")
                .build();

        ChangePasswordUserRequest changePasswordRequest2 = ChangePasswordUserRequest.builder()
                .id_user("user123")
                .oldPassword("oldPass123")
                .newPassword("newPass456")
                .confirmNewPassword("newPass456")
                .build();

        ChangePasswordUserRequest changePasswordRequest3 = ChangePasswordUserRequest.builder()
                .id_user("user456")
                .oldPassword("oldPass789")
                .newPassword("newPass789")
                .confirmNewPassword("newPass789")
                .build();

        assertEquals(changePasswordRequest1, changePasswordRequest2);
        assertNotEquals(changePasswordRequest1, changePasswordRequest3);

        assertEquals(changePasswordRequest1.hashCode(), changePasswordRequest2.hashCode());
        assertNotEquals(changePasswordRequest1.hashCode(), changePasswordRequest3.hashCode());
    }

    @Test
    void testToString() {
        ChangePasswordUserRequest changePasswordRequest = ChangePasswordUserRequest.builder()
                .id_user("user123")
                .oldPassword("oldPass123")
                .newPassword("newPass456")
                .confirmNewPassword("newPass456")
                .build();

        String expectedToString = "ChangePasswordUserRequest(id_user=user123, oldPassword=oldPass123, newPassword=newPass456, confirmNewPassword=newPass456)";
        assertEquals(expectedToString, changePasswordRequest.toString());
    }
}