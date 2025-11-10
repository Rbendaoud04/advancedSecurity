package com.rbd.advancedsecurity.utils;

public class EmailUtils {
    public static  String getEmailMessage( String name,String host,String token)
    {
        return "Hello " + name + "\n\nNew account has been created,Please click link bellow to verify your account.\n\n"
                + getVerificationUrl(host,token)+ "\n\nthe support team";
    }

    private static String getVerificationUrl(String host, String token) {
        return host+"/api/v2/users/verify/account?token="+token;
    }
    public static  String getResetPasswordMessage( String name,String host,String token)
    {
        return "Hello " + name + "\n\nTo reset your password,Please click link bellow to verify your account.\n\n"
                + getResetPasswordUrl(host,token)+ "\n\nthe support team";
    }

    private static String getResetPasswordUrl(String host, String token) {
        return host+"/verify/password?token="+token;
    }
}
