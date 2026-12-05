package com.brain.help.activity;

import android.os.Bundle;
import android.webkit.WebView;
import com.brain.help.R;

public class TelaChatbotActivity extends BaseActivity {

    private WebView wbChatbot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_chatbot);
        this.wbChatbot = findViewById(R.id.wb_chatbot);
        this.wbChatbot.getSettings().setJavaScriptEnabled(true);
        this.wbChatbot.loadUrl("https://console.dialogflow.com/api-client/demo/embedded/brain-help-chat");
    }
}
