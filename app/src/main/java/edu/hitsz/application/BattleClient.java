package edu.hitsz.application;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Maintains one TCP connection for a two-player battle. All listener calls occur off the UI thread. */
final class BattleClient {
    interface Listener {
        void onConnected();
        void onStart();
        void onRivalScore(int score);
        void onRivalDead();
        void onResult(int myScore, int rivalScore, String outcome);
        void onError(String message);
        void onDisconnected();
    }

    private final String host;
    private final int port;
    private final Listener listener;
    private volatile boolean closed;
    private Socket socket;
    private PrintWriter writer;

    BattleClient(String host, int port, Listener listener) {
        this.host = host;
        this.port = port;
        this.listener = listener;
    }

    void connect() {
        new Thread(() -> {
            try {
                socket = new Socket();
                socket.connect(new InetSocketAddress(host, port), 5000);
                writer = new PrintWriter(new BufferedWriter(new OutputStreamWriter(
                        socket.getOutputStream(), "UTF-8")), true);
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        socket.getInputStream(), "UTF-8"));
                listener.onConnected();
                String line;
                while (!closed && (line = reader.readLine()) != null) handle(line);
                if (!closed) listener.onDisconnected();
            } catch (IOException e) {
                if (!closed) listener.onError("无法连接服务器：" + e.getMessage());
            } finally {
                closeSocket();
            }
        }, "battle-network").start();
    }

    void sendScore(int score) {
        send("SCORE", score);
    }

    void sendDead(int score) {
        send("DEAD", score);
    }

    private synchronized void send(String type, int score) {
        if (closed || writer == null) return;
        JSONObject message = new JSONObject();
        try {
            message.put("type", type);
            message.put("score", score);
            writer.println(message.toString());
        } catch (JSONException ignored) {
            // The fixed message fields are always valid; keep networking failure isolated.
        }
    }

    private void handle(String line) {
        try {
            JSONObject message = new JSONObject(line);
            switch (message.optString("type")) {
                case "START": listener.onStart(); break;
                case "RIVAL_SCORE": listener.onRivalScore(message.optInt("score")); break;
                case "RIVAL_DEAD": listener.onRivalDead(); break;
                case "RESULT": listener.onResult(message.optInt("myScore"),
                        message.optInt("rivalScore"), message.optString("outcome")); break;
                case "ERROR": listener.onError(message.optString("message", "联机发生错误")); break;
                default: break;
            }
        } catch (JSONException e) {
            listener.onError("收到无法识别的服务器消息");
        }
    }

    void close() {
        closed = true;
        closeSocket();
    }

    private synchronized void closeSocket() {
        writer = null;
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            socket = null;
        }
    }
}
