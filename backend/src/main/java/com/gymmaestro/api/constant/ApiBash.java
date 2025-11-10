package com.gymmaestro.api.constant;

public class ApiBash {
    public static final String AUTH = "/api/v1/auth";
    public static final String LOGIN = "/login";
    public static final String REGISTER = "/register";
    public static final String LOGOUT = "/logout";

    public static String[] getAllPaths() {
        return new String[]{AUTH, LOGIN, REGISTER, LOGOUT};
    }
}
