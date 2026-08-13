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

//    private static final String BASE_URL = "http://192.168.1.57:2951/";
//    private static final String BASE_URL = "http://192.168.1.105:2985/";
//private static final String BASE_URL = "http://192.168.1.14:2951/";
//    private static final String BASE_URL = "http://192.168.1.57:2967/";
//    private static final String BASE_URL = "http://192.168.1.96:2985/";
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
