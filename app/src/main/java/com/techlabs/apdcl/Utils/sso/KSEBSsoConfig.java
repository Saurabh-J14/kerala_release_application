package com.techlabs.apdcl.Utils.sso;


public class KSEBSsoConfig {

    public static final String REALM_BASE_URL = "https://hris.kseb.in/ssotest/auth/realms/kseb";

    public static final String AUTH_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/auth";
    public static final String TOKEN_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/token";
    public static final String LOGOUT_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/logout";
    public static final String USERINFO_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/userinfo";

    public static final String CLIENT_ID = "pkce-client8";
    public static final String REDIRECT_URI = "http://10.0.28.214:3100/ssocallback";
    public static final String SCOPE = "openid offline_access gis";
    private static final String KSEB_SSO_GIS_LOGIN_URL = "https://hris.kseb.in/ipdstest/api/ipds/gis/AdminPanel/user/login/";
    private static final String GIS_API_KEY = "a57a53b49a258aa97021735f9b9540709004fd0ae0a583a12f24590d17c78691d4249be46dd20dae";
    private KSEBSsoConfig() {
    }
}
