package com.expense.AuthService.utils;

import com.expense.AuthService.dtos.UserInfoDTO;

public class ValidateUserUtil {

    private ValidateUserUtil(){}

    private static final String PASSWORD_REGEX =
            "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$";

    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    public static boolean validateUserPassword(UserInfoDTO userInfoDTO){
        return userInfoDTO.getPassword().matches(PASSWORD_REGEX);
    }
    public static boolean validateUserEmail(UserInfoDTO userInfoDTO){
        return userInfoDTO.getEmail().matches(EMAIL_REGEX);
    }
}
