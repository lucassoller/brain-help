package com.brain.help.util;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import com.brain.help.activity.TelaInicialActivity;
import com.brain.help.model.dto.login.LoginResponseDTO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitUtils {

    private static final long DURACAO_SESSAO_24H_MS = 24L * 60L * 60L * 1000L;
    private static final String KEY_TOKEN = "@brainhelp:token";
    private static final String KEY_DEPENDENTE = "@brainhelp:dependente";
    private static final String KEY_EXPIRES_AT = "@brainhelp:expires_at";

    private static Context appContext;
    private static SharedPreferences prefs;
    private static final Gson gson = new Gson();
    private static volatile boolean redirecionandoPor401 = false;

    public static void init(Context context) {
        if (context != null && appContext == null) {
            appContext = context.getApplicationContext();
        }
        if (prefs == null && appContext != null) {
            prefs = appContext.getSharedPreferences("brainhelp_prefs", Context.MODE_PRIVATE);
        }
    }

    public static void salvarSessao(LoginResponseDTO loginResponse) {
        if (prefs != null && loginResponse != null) {
            String token = loginResponse.getToken();
            long expiresAt = calcularExpiracaoMillis(token);

            prefs.edit()
                    .putString(KEY_TOKEN, token)
                    .putString(KEY_DEPENDENTE, gson.toJson(loginResponse))
                    .putLong(KEY_EXPIRES_AT, expiresAt)
                    .apply();
            redirecionandoPor401 = false;
        }
    }

    public static boolean isSessaoValida() {
        if (prefs == null) return false;

        String token = prefs.getString(KEY_TOKEN, null);
        String json = prefs.getString(KEY_DEPENDENTE, null);
        long expiresAt = prefs.getLong(KEY_EXPIRES_AT, -1L);

        if (token == null || token.isBlank() || json == null || json.isBlank()) {
            return false;
        }

        if (expiresAt > 0L && System.currentTimeMillis() >= expiresAt) {
            limparSessao();
            return false;
        }

        return true;
    }

    public static String getToken() {
        if (!isSessaoValida()) return null;
        return prefs.getString(KEY_TOKEN, null);
    }

    public static LoginResponseDTO getDependenteLogado() {
        if (!isSessaoValida()) return null;
        String json = prefs.getString(KEY_DEPENDENTE, null);
        return (json != null) ? gson.fromJson(json, LoginResponseDTO.class) : null;
    }

    public static void limparSessao() {
        if (prefs != null) {
            prefs.edit()
                    .remove(KEY_TOKEN)
                    .remove(KEY_DEPENDENTE)
                    .remove(KEY_EXPIRES_AT)
                    .apply();
        }
    }

    private static long calcularExpiracaoMillis(String token) {
        long fallback = System.currentTimeMillis() + DURACAO_SESSAO_24H_MS;
        if (token == null || token.isBlank()) return fallback;

        try {
            String rawJwt = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
            String[] partes = rawJwt.split("\\.");
            if (partes.length < 2) return fallback;

            byte[] decoded = Base64.decode(partes[1], Base64.URL_SAFE | Base64.NO_WRAP);
            String payloadJson = new String(decoded, StandardCharsets.UTF_8);
            JSONObject payload = new JSONObject(payloadJson);

            if (payload.has("exp")) {
                long expSec = payload.optLong("exp", 0L);
                if (expSec > 0L) {
                    return expSec * 1000L;
                }
            }
        } catch (Exception ignored) {
        }

        return fallback;
    }

    private static void tratarSessaoExpirada() {
        limparSessao();
        if (appContext == null || redirecionandoPor401) return;

        redirecionandoPor401 = true;
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Intent intent = new Intent(appContext, TelaInicialActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                appContext.startActivity(intent);
            } catch (Exception ignored) {
            } finally {
                redirecionandoPor401 = false;
            }
        });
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
                Request request = chain.request();
                Response response = chain.proceed(request);
                boolean ehRotaAuth = request.url().encodedPath().contains("/auth/login")
                        || request.url().encodedPath().contains("/login");

                if (response.code() == 401 && !ehRotaAuth) {
                    tratarSessaoExpirada();
                }
                return response;
            })
            .build();

    // insira aqui o endereço da sua rede se não for usar o emulador ou testar em produção
    // insira aqui o endereço da sua rede se não for usar o emulador ou testar em produção
    // insira aqui o endereço da sua rede se não for usar o emulador ou testar em produção

    public static Retrofit retrofit = new Retrofit.Builder()
            //.baseUrl("http://10.0.2.2:8080/") // Emulador Android -> localhost do PC
            //.baseUrl("https://brain-help-production.up.railway.app/") // Produção (Railway)
            .baseUrl("http://192.168.1.5:8080/")

            .client(client)
            .addConverterFactory(GsonConverterFactory.create(
                    new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS").create()))
            .build();
}