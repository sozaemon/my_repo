package com.arif.hrs.auth.constant;

public class AuthConstant {
  private AuthConstant() {
  }

  public static final String AUTH_HEADER = "Authorization";
  public static final String BEARER_PREFIX = "Bearer";

  // JWT Additional Claims
  public static final String CLAIMS_EMAIL = "claims_email";
  public static final String CLAIMS_ROLE = "claims_role";
  public static final String CLAIMS_USERNAME = "claims_username";

  public static final String JWT_KEY = "hrs-jwt-authentication-key";
  public static final String JWT_KEY_REFRESH = "hrs-jwt-authentication-key-refresh";

  public static final String REFRESH_REQUEST = "/refresh-token";

  // this white list request that need ROLE authorization
  public static final String[] AUTH_WHITE_LIST = {
      "/api-docs",
      "/swagger-ui/index.html",
      "/api/auth/refresh-token",
      "/api/user",
      "/api/user/user-roles",
      "/api/user/update-password",
      "/api/permission/list"
  };

  // this white list request that need authentication token
  public static final String[] FILTER_WHITE_LIST = {
      "/api/auth/login",
      "/api/auth/logout",
      "/api/auth/user-roles",
      "/api-docs",
      "/swagger-ui/index.html"
  };
}
