package com.techlabs.apdcl.Utils.sso;

import com.techlabs.apdcl.BuildConfig;

public class KSEBSsoConfig {

    public static final String REALM_BASE_URL = BuildConfig.KSEB_SSO_REALM_BASE_URL;

    public static final String AUTH_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/auth";
    public static final String TOKEN_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/token";
    public static final String LOGOUT_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/logout";
    public static final String USERINFO_ENDPOINT = REALM_BASE_URL + "/protocol/openid-connect/userinfo";

    public static final String CLIENT_ID = BuildConfig.KSEB_SSO_CLIENT_ID;
    public static final String REDIRECT_URI = BuildConfig.KSEB_SSO_REDIRECT_URI;
    public static final String SCOPE = "openid offline_access gis";
}
