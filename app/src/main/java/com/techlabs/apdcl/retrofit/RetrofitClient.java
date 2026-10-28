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
//    private static final String BASE_URL = "http://103.98.39.76:3100/api/";
//    private static final String BASE_URL = "http://192.168.1.57:2967/";
//    private static final String BASE_URL = "http://192.168.1.194:3100/";
    private static final String BASE_URL = "http://192.168.1.101:2951/";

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
                                    builder.header("Authorization", "Bearer " + accessToken);
                                }
                            }

                            return chain.proceed(builder.build());
                        }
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
}
