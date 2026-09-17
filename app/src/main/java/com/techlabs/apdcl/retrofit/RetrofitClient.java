package com.techlabs.apdcl.retrofit;

import android.content.Context;
import androidx.annotation.NonNull;

import com.techlabs.apdcl.BuildConfig; // Ensure this is imported for the debug check
import com.techlabs.apdcl.Utils.PrefManager;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // Note: Since this is HTTP (not HTTPS), ensure android:usesCleartextTraffic="true"
    // is set in your AndroidManifest.xml for Android 9+ (API 28+).
//    private static final String BASE_URL = "http://103.8.43.36:3100/api/";
    private static final String BASE_URL = "http://192.168.1.29:3100/api/";
//    private static final String BASE_URL = "http://192.168.1.101:2951/";

    // volatile ensures thread-safe initialization
    private static volatile Retrofit retrofit = null;

    // Synchronized to prevent multiple instances if called concurrently by different threads
    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            synchronized (RetrofitClient.class) {
                if (retrofit == null) {
                    final Context appContext = context.getApplicationContext();

                    // Initialize PrefManager once per Retrofit client, not on every request
                    final PrefManager pref = new PrefManager(appContext);

                    OkHttpClient.Builder httpClient = new OkHttpClient.Builder()
                            // Changed to 30 seconds. Adjust to 60 if you have slow internal servers,
                            // but 5 minutes is too long for standard REST calls.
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

                            // Cleaned up logic and naming
                            boolean isLoginApi = requestUrl.contains("AdminPanel/user/login/");
                            boolean isLogoutApi = requestUrl.contains("AdminPanel/user/logout/");
                            boolean isOrumanetApi = requestUrl.contains("AdminPanel/user/orumanet-landing/");

                            // Added isOrumanetApi to the exclusion check (assuming that was your intent)
                            if (!isLoginApi && !isLogoutApi && !isOrumanetApi) {
                                String accessToken = pref.getAccessToken();
                                if (accessToken != null && !accessToken.trim().isEmpty()) {
                                    builder.header("Authorization", "Bearer " + accessToken);
                                }
                            }

                            return chain.proceed(builder.build());
                        }
                    });

                    // Only log bodies in Debug builds to protect user data in Release builds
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
}

/*
package com.techlabs.apdcl.retrofit;

import android.content.Context;

import androidx.annotation.NonNull;

import com.techlabs.apdcl.Utils.PrefManager;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

//    private static final String BASE_URL = "http://103.8.43.36:2951/";

    private static final String BASE_URL = "http://192.168.1.101:2951/";
//    private static final String BASE_URL = "http://192.168.1.105:2985/";
//private static final String BASE_URL = "http://192.168.1.14:2951/";
//    private static final String BASE_URL = "http://192.168.1.57:2967/";
//    private static final String BASE_URL = "http://192.168.1.14:8100/";
    private static Retrofit retrofit = null;

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            final Context appContext = context.getApplicationContext();

            OkHttpClient.Builder httpClient = new OkHttpClient.Builder()
                    .connectTimeout(5, TimeUnit.MINUTES)
                    .readTimeout(5, TimeUnit.MINUTES)
                    .writeTimeout(5, TimeUnit.MINUTES);

            httpClient.addInterceptor(new Interceptor() {
                @NonNull
                @Override
                public Response intercept(@NonNull Chain chain) throws IOException {
                    Request originalRequest = chain.request();
                    Request.Builder builder = originalRequest.newBuilder();

                    String requestUrl = originalRequest.url().encodedPath();
                    boolean isLoginApi = requestUrl.contains("AdminPanel/user/loginNew/");
                    boolean isVerifyOtpApi = requestUrl.contains("AdminPanel/user/logout/");
                    boolean isOrumanetApi = requestUrl.contains("AdminPanel/user/orumanet-landing/");

                    if (!isLoginApi && !isVerifyOtpApi) {
                        PrefManager pref = new PrefManager(appContext);
                        String accessToken = pref.getAccessToken();
                        if (accessToken != null && !accessToken.isEmpty()) {
                            builder.header("Authorization", "Bearer " + accessToken);
                        }
                    }

                    return chain.proceed(builder.build());
                }
            });

            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            httpClient.addInterceptor(loggingInterceptor);

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(httpClient.build())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

}
*/
