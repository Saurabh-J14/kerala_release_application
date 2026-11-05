package com.techlabs.apdcl.retrofit;

import android.content.Context;
import androidx.annotation.NonNull;

import com.techlabs.apdcl.BuildConfig; // Ensure this is imported for the debug check
import com.techlabs.apdcl.Utils.PrefManager;

import androidx.annotation.Nullable;

import com.techlabs.apdcl.Utils.sso.KSEBSsoManager;

import net.openid.appauth.AuthState;

import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://hris.kseb.in/ipdstest/api/ipds/gis/";
//    private static final String BASE_URL = "http://103.98.39.76:3100/api/";
//    private static final String BASE_URL = "http://192.168.1.57:2967/";
//    private static final String BASE_URL = "http://192.168.1.194:3100/";
//    private static final String BASE_URL = "http://192.168.1.101:2951/";
    private static final String KSEB_GATEWAY_HOST = "hris.kseb.in";

    private static volatile Retrofit retrofit = null;

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            synchronized (RetrofitClient.class) {
                if (retrofit == null) {
                    final Context appContext = context.getApplicationContext();

                    final PrefManager pref = new PrefManager(appContext);

                    OkHttpClient.Builder httpClient = new OkHttpClient.Builder()

                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(30, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS);

                    httpClient.addInterceptor(new Interceptor() {
                        @NonNull
                        @Override
                        public Response intercept(@NonNull Chain chain) throws IOException {
                            Request originalRequest = chain.request();
                            Request.Builder builder = originalRequest.newBuilder();

                            String requestUrl = originalRequest.url().encodedPath();

                            boolean isLoginApi = requestUrl.contains("AdminPanel/user/login/");
                            boolean isOrumanetApi = requestUrl.contains("AdminPanel/user/orumanet-landing/");

                            if (!isLoginApi && !isOrumanetApi) {
                                String accessToken = pref.getAccessToken();
                                if (accessToken != null && !accessToken.trim().isEmpty()) {
                                    builder.header("x-na-token", accessToken);
                                }
                            }

                            if (KSEB_GATEWAY_HOST.equals(originalRequest.url().host())) {
                                builder.header("x-api-key", BuildConfig.KSEB_GATEWAY_API_KEY);
                                String ssoToken = pref.getKsebSsoAccessToken();
                                if (ssoToken != null && !ssoToken.trim().isEmpty()) {
                                    builder.header("Authorization", "Bearer " + ssoToken);
                                }
                            }

                            return chain.proceed(builder.build());
                        }
                    });

                    httpClient.authenticator((route, response) -> {
                        if (!KSEB_GATEWAY_HOST.equals(response.request().url().host()) || response.priorResponse() != null) {
                            return null;
                        }
                        String newToken = refreshSsoToken(appContext, pref, response.request().header("Authorization"));
                        if (newToken == null) {
                            return null;
                        }
                        return response.request().newBuilder().header("Authorization", "Bearer " + newToken).build();
                    });

                    if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
                        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
                        httpClient.addInterceptor(loggingInterceptor);
                    }

                    retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(httpClient.build())
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }

    private static synchronized String refreshSsoToken(Context context, PrefManager pref, String failedAuthHeader) {
        String current = pref.getKsebSsoAccessToken();
        if (current != null && !current.isEmpty() && !("Bearer " + current).equals(failedAuthHeader)) {
            return current;
        }
        final String[] token = {null};
        CountDownLatch latch = new CountDownLatch(1);
        KSEBSsoManager ssoManager = new KSEBSsoManager(context);
        ssoManager.refreshToken(new KSEBSsoManager.Callback() {
            @Override
            public void onSuccess(@NonNull AuthState authState, @Nullable JSONObject idTokenClaims) {
                token[0] = pref.getKsebSsoAccessToken();
                latch.countDown();
            }

            @Override
            public void onFailure(@NonNull String message) {
                latch.countDown();
            }
        });
        try {
            latch.await(20, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            ssoManager.dispose();
        }
        return token[0];
    }
}
