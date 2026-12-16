package edu.hitsz.battle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal authoritative room coordinator for the Android two-player battle.
 * It pairs exactly two clients, forwards scores, and publishes a result only
 * after both clients report that their local game has ended.
 */
public final class BattleServer {
    private static final int PORT = 8888;
    private static final Object MATCH_LOCK = new Object();
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<String, Client> WAITING = new HashMap<>();
    private static final Set<String> DIFFICULTIES = Set.of("EASY", "NORMAL", "HARD");
    private static final Pattern DIFFICULTY = Pattern.compile("\"difficulty\"\\s*:\\s*\"([A-Z]+)\"");

    private BattleServer() { }

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Battle server listening on port " + PORT);
            while (true) {
                Client client = new Client(server.accept(), NEXT_ID.getAndIncrement());
                System.out.println("Player " + client.id + " connected");
                new Thread(client::readLoop, "battle-player-" + client.id).start();
            }
        }
    }

    private static void pair(Client client, String difficulty) {
        synchronized (MATCH_LOCK) {
            Client first = WAITING.remove(difficulty);
            if (first == null) {
                WAITING.put(difficulty, client);
                client.send("{\"type\":\"WAITING\"}");
                return;
            }
            Room room = new Room(first, client);
            first.room = room;
            client.room = room;
            room.start();
        }
    }

    private static void disconnected(Client client) {
        synchronized (MATCH_LOCK) {
            WAITING.values().removeIf(waiting -> waiting == client);
        }
        if (client.room != null) client.room.disconnected(client);
        System.out.println("Player " + client.id + " disconnected");
    }

    private static final class Client {
        final Socket socket;
        final int id;
        final BufferedReader in;
        final PrintWriter out;
        volatile Room room;

        Client(Socket socket, int id) throws IOException {
            this.socket = socket;
            this.id = id;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8)), true);
        }

        void readLoop() {
            try {
                socket.setSoTimeout(10000);
                String join = in.readLine();
                String difficulty = join == null ? "" : Room.value(DIFFICULTY, join);
                if (!DIFFICULTIES.contains(difficulty) || !"JOIN".equals(Room.value(Room.TYPE, join))) {
                    send("{\"type\":\"ERROR\",\"message\":\"请更新客户端并选择难度\"}");
                    return;
                }
                socket.setSoTimeout(0);
                pair(this, difficulty);
                String line;
                while ((line = in.readLine()) != null) {
                    Room current = room;
                    if (current != null) current.receive(this, line);
                }
            } catch (IOException ignored) {
                // Closing a socket naturally ends its read loop.
            } finally {
                close();
                disconnected(this);
            }
        }

        synchronized void send(String json) {
            out.println(json);
        }

        void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private static final class Room {
        private static final Pattern TYPE = Pattern.compile("\\\"type\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"");
        private static final Pattern SCORE = Pattern.compile("\\\"score\\\"\\s*:\\s*(\\d+)");
        final Client first;
        final Client second;
        private int firstScore;
        private int secondScore;
        private boolean firstDead;
        private boolean secondDead;
        private boolean finished;

        Room(Client first, Client second) {
            this.first = first;
            this.second = second;
        }

        void start() {
            first.send("{\"type\":\"START\"}");
            second.send("{\"type\":\"START\"}");
            System.out.println("Started room for players " + first.id + " and " + second.id);
        }

        synchronized void receive(Client sender, String line) {
            if (finished || (sender == first ? firstDead : secondDead)) return;
            String type = value(TYPE, line);
            if (!"SCORE".equals(type) && !"DEAD".equals(type)) return;
            int score = number(line);
            if (score < 0) return;
            if ("SCORE".equals(type)) {
                setScore(sender, score);
                opponent(sender).send("{\"type\":\"RIVAL_SCORE\",\"score\":" + score + "}");
            } else if ("DEAD".equals(type)) {
                setScore(sender, score);
                setDead(sender);
                opponent(sender).send("{\"type\":\"RIVAL_DEAD\"}");
                if (firstDead && secondDead) finish();
            }
        }

        synchronized void disconnected(Client sender) {
            if (finished) return;
            finished = true;
            Client rival = opponent(sender);
            rival.send("{\"type\":\"ERROR\",\"message\":\"对手已断开连接\"}");
            rival.close();
        }

        private void finish() {
            finished = true;
            first.send(result(firstScore, secondScore));
            second.send(result(secondScore, firstScore));
            System.out.println("Finished room: " + firstScore + " vs " + secondScore);
        }

        private static String result(int mine, int rival) {
            String outcome = mine > rival ? "WIN" : mine < rival ? "LOSE" : "DRAW";
            return "{\"type\":\"RESULT\",\"myScore\":" + mine
                    + ",\"rivalScore\":" + rival + ",\"outcome\":\"" + outcome + "\"}";
        }

        private Client opponent(Client client) {
            return client == first ? second : first;
        }

        private void setScore(Client client, int score) {
            if (client == first) firstScore = score;
            else secondScore = score;
        }

        private void setDead(Client client) {
            if (client == first) firstDead = true;
            else secondDead = true;
        }

        private static String value(Pattern pattern, String text) {
            Matcher matcher = pattern.matcher(text);
            return matcher.find() ? matcher.group(1) : "";
        }

        private static int number(String text) {
            Matcher matcher = SCORE.matcher(text);
            try {
                return matcher.find() ? Integer.parseInt(matcher.group(1)) : -1;
            } catch (NumberFormatException e) {
                return -1;
            }
        }
    }
}
