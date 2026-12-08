package com.brain.help.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.brain.help.R;
import com.google.gson.Gson;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Response;

public final class AppUtils {

    private AppUtils() {
        // Evita instanciação
    }

    // =========================================================================
    // 1. MÁSCARAS DE INPUT (Data, Hora, Telefone, CEP)
    // =========================================================================

    public static void aplicarMascaraHora(EditText editText) {
        aplicarMascaraGenerica(editText, "##:##", 4);
    }

    public static void aplicarMascaraData(EditText editText) {
        aplicarMascaraGenerica(editText, "##/##/####", 8);
    }

    public static void aplicarMascaraCep(EditText editText) {
        aplicarMascaraGenerica(editText, "#####-###", 8);
    }

    public static void aplicarMascaraTelefone(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String digits = removerNaoNumericos(s.toString());
                if (digits.length() > 11) {
                    digits = digits.substring(0, 11);
                }

                String mascara = digits.length() > 10 ? "(##) #####-####" : "(##) ####-####";
                String formatado = formatarComMascara(digits, mascara);

                isUpdating = true;
                editText.setText(formatado);
                editText.setSelection(formatado.length());
                isUpdating = false;
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private static void aplicarMascaraGenerica(EditText editText, String mascara, int maxDigitos) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isUpdating) return;

                String digits = removerNaoNumericos(s.toString());
                if (digits.length() > maxDigitos) {
                    digits = digits.substring(0, maxDigitos);
                }

                String formatado = formatarComMascara(digits, mascara);

                isUpdating = true;
                editText.setText(formatado);
                editText.setSelection(formatado.length());
                isUpdating = false;
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private static String formatarComMascara(String digits, String mascara) {
        StringBuilder resultado = new StringBuilder();
        int indiceDigito = 0;

        for (int i = 0; i < mascara.length() && indiceDigito < digits.length(); i++) {
            char m = mascara.charAt(i);
            if (m == '#') {
                resultado.append(digits.charAt(indiceDigito));
                indiceDigito++;
            } else {
                resultado.append(m);
            }
        }
        return resultado.toString();
    }

    public static String formatarTelefone(String telefone) {
        String digits = removerNaoNumericos(telefone);
        if (digits.isEmpty()) return "";
        if (digits.length() > 11) {
            digits = digits.substring(0, 11);
        }
        String mascara = digits.length() > 10 ? "(##) #####-####" : "(##) ####-####";
        return formatarComMascara(digits, mascara);
    }

    public static String removerNaoNumericos(String texto) {
        return texto == null ? "" : texto.replaceAll("[^\\d]", "");
    }

    // =========================================================================
    // 2. CONVERSÃO E FORMATAÇÃO DE DATAS E TEMPO
    // =========================================================================

    /** Converte "dd/MM/yyyy" (tela) para "yyyy-MM-dd" (API Spring Boot) */
    public static String converterDataBrParaIso(String dataBr) {
        if (dataBr == null || dataBr.trim().isEmpty()) return null;
        SimpleDateFormat entrada = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        entrada.setLenient(false);
        SimpleDateFormat saida = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date date = entrada.parse(dataBr.trim());
            return date != null ? saida.format(date) : null;
        } catch (ParseException e) {
            return null;
        }
    }

    /** Converte "dd/MM/yyyy" + "HH:mm" (tela) para "yyyy-MM-dd'T'HH:mm:ss" (API Spring Boot) */
    public static String converterDataHoraBrParaIso(String dataBr, String horaBr) {
        if (dataBr == null || dataBr.trim().isEmpty() || horaBr == null || horaBr.trim().isEmpty()) {
            return null;
        }
        SimpleDateFormat entrada = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        entrada.setLenient(false);
        SimpleDateFormat saida = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:00", Locale.getDefault());
        try {
            Date date = entrada.parse(dataBr.trim() + " " + horaBr.trim());
            return date != null ? saida.format(date) : null;
        } catch (ParseException e) {
            return null;
        }
    }

    /** Converte "yyyy-MM-dd" (API) para "dd/MM/yyyy" (tela) */
    public static String converterDataIsoParaBr(String dataIso) {
        if (dataIso == null || dataIso.isEmpty()) return "";
        String apenasData = dataIso.length() >= 10 ? dataIso.substring(0, 10) : dataIso;
        SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat saida = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date date = entrada.parse(apenasData);
            return date != null ? saida.format(date) : dataIso;
        } catch (ParseException e) {
            return dataIso;
        }
    }

    /** Converte "yyyy-MM-dd'T'HH:mm:ss" (API) para "dd/MM/yyyy HH:mm" */
    public static String formatarDataHoraIso(String dataIso) {
        if (dataIso == null || dataIso.isEmpty()) return "";
        String limpo = dataIso.length() >= 19 ? dataIso.substring(0, 19) : dataIso;
        SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        SimpleDateFormat saida = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
        try {
            Date date = entrada.parse(limpo);
            return date != null ? saida.format(date) : dataIso;
        } catch (ParseException e) {
            return dataIso;
        }
    }

    /** Extrai "dd/MM/yyyy" de uma string ISO "yyyy-MM-dd'T'HH:mm:ss" */
    public static String extrairDataBrDeIso(String dataHoraIso) {
        if (dataHoraIso == null || dataHoraIso.length() < 10) return "";
        return converterDataIsoParaBr(dataHoraIso.substring(0, 10));
    }

    /** Extrai "HH:mm" de uma string ISO "yyyy-MM-dd'T'HH:mm:ss" */
    public static String extrairHoraDeIso(String dataHoraIso) {
        if (dataHoraIso == null || dataHoraIso.length() < 16) return "";
        return dataHoraIso.substring(11, 16);
    }

    /** Formata segundos por extenso: "2 minutos e 5 segundos" */
    public static String formatarTempoExtenso(Integer tempoSegundos) {
        if (tempoSegundos == null) return "-";
        int min = tempoSegundos / 60;
        int seg = tempoSegundos % 60;

        String textoMin = min + (min == 1 ? " minuto" : " minutos");
        String textoSeg = seg + (seg == 1 ? " segundo" : " segundos");

        if (min > 0 && seg > 0) return textoMin + " e " + textoSeg;
        if (min > 0) return textoMin;
        return textoSeg;
    }

    // =========================================================================
    // 3. IMAGENS / BASE64 (Carregar em ImageView e converter)
    // =========================================================================

    /** Carrega uma string Base64 num ImageView ou aplica a imagem padrão */
    public static void carregarImagemBase64(ImageView imageView, String base64, int placeholderResId) {
        if (base64 != null && !base64.trim().isEmpty()) {
            try {
                // Remove prefixo data:image/...;base64, caso exista
                String limpo = base64.contains(",") ? base64.substring(base64.indexOf(",") + 1) : base64;
                Bitmap bitmap = BitmapUtils.base64ToBitmap(limpo);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        imageView.setImageResource(placeholderResId);
    }

    /** Sobrecarga usando @drawable/sem_foto como padrão */
    public static void carregarImagemBase64(ImageView imageView, String base64) {
        carregarImagemBase64(imageView, base64, R.drawable.sem_foto);
    }

    public static String bitmapParaBase64(Bitmap bitmap) {
        if (bitmap == null) return null;
        return BitmapUtils.bitmapToBase64(bitmap);
    }

    // =========================================================================
    // 4. VISIBILIDADE DE SENHA ("OLHINHOS")
    // =========================================================================

    /** Configura automaticamente o clique do olhinho para alternar a senha */
    public static void configurarToggleSenha(EditText editText, ImageView iconeOlho) {
        iconeOlho.setOnClickListener(v -> {
            boolean estaOculta = editText.getTransformationMethod() instanceof PasswordTransformationMethod;
            int cursorPos = editText.getSelectionEnd();

            if (estaOculta) {
                editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                iconeOlho.setImageResource(R.drawable.eye2);
            } else {
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                iconeOlho.setImageResource(R.drawable.eye);
            }

            if (cursorPos >= 0) {
                editText.setSelection(cursorPos);
            }
        });
    }

    // =========================================================================
    // 5. TRATAMENTO DE ERROS DO RETROFIT
    // =========================================================================

    public static void exibirErroApi(Context context, Response<?> response, String mensagemPadrao) {
        try {
            if (response != null && response.errorBody() != null) {
                Gson gson = new Gson();
                MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                if (message != null && message.getMessage() != null && !message.getMessage().isEmpty()) {
                    Toast.makeText(context, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        int code = response != null ? response.code() : 0;
        Toast.makeText(context, mensagemPadrao + " (" + code + ")", Toast.LENGTH_SHORT).show();
    }
}