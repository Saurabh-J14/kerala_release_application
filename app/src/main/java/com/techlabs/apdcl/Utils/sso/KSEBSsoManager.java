package com.techlabs.apdcl.Utils.sso;

import android.app.Activity;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.techlabs.apdcl.Utils.PrefManager;

import net.openid.appauth.AuthState;
import net.openid.appauth.AuthorizationException;
import net.openid.appauth.AuthorizationRequest;
import net.openid.appauth.AuthorizationResponse;
import net.openid.appauth.AuthorizationService;
import net.openid.appauth.AuthorizationServiceConfiguration;
import net.openid.appauth.ResponseTypeValues;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;


public class KSEBSsoManager {

    private static final String TAG = "KSEBSsoManager";

    public interface Callback {
        void onSuccess(@NonNull AuthState authState, @Nullable JSONObject idTokenClaims);

        void onFailure(@NonNull String message);
    }

    public interface UserInfoCallback {
        void onSuccess(@NonNull JSONObject userInfo);

        void onFailure(@NonNull String message);
    }

    public interface LogoutCallback {
        void onSuccess();

        void onFailure(@NonNull String message);
    }

    private final PrefManager prefManager;
    private final AuthorizationService authService;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public KSEBSsoManager(Activity activity) {
        this.prefManager = new PrefManager(activity);
        this.authService = new AuthorizationService(activity);
    }

    private AuthorizationServiceConfiguration serviceConfig() {
        return new AuthorizationServiceConfiguration(
                Uri.parse(KSEBSsoConfig.AUTH_ENDPOINT),
                Uri.parse(KSEBSsoConfig.TOKEN_ENDPOINT),
                null,
                Uri.parse(KSEBSsoConfig.LOGOUT_ENDPOINT)
        );
    }

    /**
     * pkce-client8's redirect_uri is a plain http:// URL on our own backend, not a custom
     * app scheme, so it can't be caught via an Android deep-link intent-filter. The login page
     * is instead loaded in-app (see KSEBSsoWebViewActivity), which watches page navigations and
     * intercepts the redirect before it ever loads.
     */
    public AuthorizationRequest buildAuthRequest() {
        return new AuthorizationRequest.Builder(
                serviceConfig(),
                KSEBSsoConfig.CLIENT_ID,
                ResponseTypeValues.CODE,
                Uri.parse(KSEBSsoConfig.REDIRECT_URI))
                .setScope(KSEBSsoConfig.SCOPE)
                .build();
    }

    /**
     * Call once the WebView has intercepted a navigation to KSEBSsoConfig.REDIRECT_URI.
     * @param requestJson the serialized AuthorizationRequest from buildAuthRequest() (round-tripped
     *                     through the WebView activity so the PKCE code_verifier survives)
     * @param code the "code" query param from the intercepted redirect URL, or null
     * @param state the "state" query param from the intercepted redirect URL, or null
     * @param errorCode the "error" query param from the intercepted redirect URL, or null
     */
    public void handleWebViewRedirect(@NonNull String requestJson, @Nullable String code, @Nullable String state,
                                       @Nullable String errorCode, @NonNull Callback callback) {
        if (errorCode != null) {
            callback.onFailure(errorCode);
            return;
        }
        if (code == null || code.trim().isEmpty()) {
            callback.onFailure("No authorization code received");
            return;
        }

        AuthorizationRequest request;
        try {
            request = AuthorizationRequest.jsonDeserialize(requestJson);
        } catch (JSONException e) {
            callback.onFailure("Failed to restore authorization request");
            return;
        }

        if (request.getState() != null && !request.getState().equals(state)) {
            callback.onFailure("State mismatch - possible CSRF, aborting login");
            return;
        }

        AuthorizationResponse response = new AuthorizationResponse.Builder(request)
                .setAuthorizationCode(code)
                .setState(state)
                .build();

        AuthState authState = new AuthState(response, null);

        authService.performTokenRequest(
                response.createTokenExchangeRequest(),
                (tokenResponse, exception) -> {
                    if (exception != null) {
                        callback.onFailure(exception.error != null ? exception.error : String.valueOf(exception.getMessage()));
                        return;
                    }
                    authState.update(tokenResponse, null);
                    prefManager.setKsebSsoAuthState(authState.jsonSerializeString());
                    storeAndLogAccessTokenClaims(tokenResponse != null ? tokenResponse.accessToken : null);
                    callback.onSuccess(authState, IdTokenClaims(tokenResponse != null ? tokenResponse.idToken : null));
                }
        );
    }

    public void refreshToken(@NonNull Callback callback) {
        AuthState authState = loadAuthState();
        if (authState == null) {
            callback.onFailure("No stored KSEB SSO session");
            return;
        }
        authState.performActionWithFreshTokens(authService, (accessToken, idToken, ex) -> {
            if (ex != null) {
                callback.onFailure(ex.error != null ? ex.error : String.valueOf(ex.getMessage()));
                return;
            }
            prefManager.setKsebSsoAuthState(authState.jsonSerializeString());
            // Keep the GIS token (from the gateway login) for the GIS APIs, only the SSO token is refreshed here
            prefManager.setKsebSsoAccessToken(accessToken);
            storeAndLogAccessTokenClaims(accessToken);
            callback.onSuccess(authState, IdTokenClaims(idToken));
        });
    }

    /** Decodes the access token's payload, stores it, and logs it (visible in Logcat for on-device testing). */
    private void storeAndLogAccessTokenClaims(@Nullable String accessToken) {
        JSONObject claims = IdTokenClaims(accessToken);
        if (claims == null) {
            return;
        }
        prefManager.setKsebAccessTokenClaims(claims.toString());
        Log.d(TAG, "Decoded access token claims: " + claims);
    }


    public void fetchUserInfo(@NonNull String accessToken, @NonNull UserInfoCallback callback) {
        Request request = new Request.Builder()
                .url(KSEBSsoConfig.USERINFO_ENDPOINT)
                .get()
                .addHeader("Authorization", "Bearer " + accessToken)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        httpClient.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
                mainHandler.post(() -> callback.onFailure(String.valueOf(e.getMessage())));
            }

            @Override
            public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) {
                try (ResponseBody body = response.body()) {
                    String bodyStr = body != null ? body.string() : "";
                    if (!response.isSuccessful()) {
                        int code = response.code();
                        mainHandler.post(() -> callback.onFailure("HTTP " + code));
                        return;
                    }
                    JSONObject json = new JSONObject(bodyStr);
                    mainHandler.post(() -> callback.onSuccess(json));
                } catch (JSONException | IOException e) {
                    Log.e(TAG, "Failed to parse userinfo response", e);
                    mainHandler.post(() -> callback.onFailure("Failed to parse userinfo response"));
                }
            }
        });
    }

    public void logout(@NonNull LogoutCallback callback) {
        AuthState authState = loadAuthState();
        String refreshToken = authState != null ? authState.getRefreshToken() : null;
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            clearSession();
            callback.onSuccess();
            return;
        }

        RequestBody formBody = new FormBody.Builder()
                .add("client_id", KSEBSsoConfig.CLIENT_ID)
                .add("refresh_token", refreshToken)
                .build();

        Request request = new Request.Builder()
                .url(KSEBSsoConfig.LOGOUT_ENDPOINT)
                .post(formBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build();

        httpClient.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
                clearSession();
                mainHandler.post(() -> callback.onFailure(String.valueOf(e.getMessage())));
            }

            @Override
            public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) {
                clearSession();
                boolean success = response.isSuccessful();
                int code = response.code();
                response.close();
                mainHandler.post(() -> {
                    if (success) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure("HTTP " + code);
                    }
                });
            }
        });
    }

    @Nullable
    public AuthState loadAuthState() {
        String json = prefManager.getKsebSsoAuthState();
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            return AuthState.jsonDeserialize(json);
        } catch (JSONException e) {
            Log.e(TAG, "Failed to deserialize stored AuthState", e);
            return null;
        }
    }

    public void clearSession() {
        prefManager.setKsebSsoAuthState("");
    }

    public void dispose() {
        authService.dispose();
    }

    @Nullable
    private JSONObject IdTokenClaims(@Nullable String idToken) {
        if (idToken == null) {
            return null;
        }
        try {
            String[] parts = idToken.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            byte[] decoded = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            return new JSONObject(new String(decoded, StandardCharsets.UTF_8));
        } catch (Exception e) {
            Log.e(TAG, "Failed to decode ID token claims", e);
            return null;
        }
    }
}
