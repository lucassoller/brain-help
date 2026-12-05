package com.brain.help.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.brain.help.model.dto.login.LoginResponseDTO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitUtils {

    private static SharedPreferences prefs;
    private static final Gson gson = new Gson();

    public static void init(Context context) {
        if (prefs == null) {
            prefs = context.getApplicationContext()
                    .getSharedPreferences("brainhelp_prefs", Context.MODE_PRIVATE);
        }
    }

    public static void salvarSessao(LoginResponseDTO loginResponse) {
        if (prefs != null && loginResponse != null) {
            prefs.edit()
                    .putString("@brainhelp:token", loginResponse.getToken())
                    .putString("@brainhelp:dependente", gson.toJson(loginResponse))
                    .apply();
        }
    }

    public static String getToken() {
        return (prefs != null) ? prefs.getString("@brainhelp:token", null) : null;
    }

    public static LoginResponseDTO getDependenteLogado() {
        if (prefs == null) return null;
        String json = prefs.getString("@brainhelp:dependente", null);
        return (json != null) ? gson.fromJson(json, LoginResponseDTO.class) : null;
    }

    public static void limparSessao() {
        if (prefs != null) {
            prefs.edit()
                    .remove("@brainhelp:token")
                    .remove("@brainhelp:dependente")
                    .apply();
        }
    }

    static OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.MINUTES)
            .writeTimeout(5, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .addInterceptor(chain -> {
                Request original = chain.request();
                String token = getToken();

                if (token != null && !token.isEmpty()) {
                    Request request = original.newBuilder()
                            .header("Authorization", "Bearer " + token)
                            .build();
                    return chain.proceed(request);
                }
                return chain.proceed(original);
            })
            .addInterceptor(chain -> {
                Response response = chain.proceed(chain.request());
                if (response.code() == 401) {
                    limparSessao();
                }
                return response;
            })
            .build();

    public static Retrofit retrofit = new Retrofit.Builder()
            //.baseUrl("http://10.0.2.2:8080/") // Emulador Android -> localhost do PC
            //.baseUrl("https://brain-help-production.up.railway.app/") // Produção (Railway)
            .baseUrl("http://192.168.1.7:8080/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(
                    new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").create()))
            .build();
}