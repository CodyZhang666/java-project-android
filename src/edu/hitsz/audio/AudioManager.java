package edu.hitsz.audio;

import javax.sound.sampled.*;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 音效管理器
 * 负责游戏背景音乐和各种音效的播放
 */
public class AudioManager {

    // 单例实例
    private static AudioManager instance;

    // 音频剪辑缓存
    private Map<String, Clip> audioClips;

    // 当前播放的背景音乐
    private Clip currentBGM;

    // Boss专属背景音乐
    private Clip bossBGM;

    // 私有构造函数
    private AudioManager() {
        audioClips = new HashMap<>();
    }

    // 获取单例实例
    public static AudioManager getInstance() {
        if (instance == null) {
            synchronized (AudioManager.class) {
                if (instance == null) {
                    instance = new AudioManager();
                }
            }
        }
        return instance;
    }

    /**
     * 加载音频文件
     * @param name 音频名称
     * @param resourcePath 资源路径
     */
    public void loadAudio(String name, String resourcePath) {
        try {
            InputStream audioStream = getClass().getResourceAsStream(resourcePath);
            if (audioStream == null) {
                System.err.println("音频文件未找到: " + resourcePath);
                return;
            }
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioStream);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            audioClips.put(name, clip);
        } catch (Exception e) {
            System.err.println("加载音频失败: " + resourcePath + " - " + e.getMessage());
        }
    }

    /**
     * 播放音效（不循环）
     * @param name 音频名称
     */
    public void playSound(String name) {
        Clip clip = audioClips.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
        }
    }

    /**
     * 循环播放背景音乐
     * @param name 音频名称
     */
    public void playBGM(String name) {
        // 停止当前背景音乐
        stopBGM();

        Clip clip = audioClips.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            currentBGM = clip;
        }
    }

    /**
     * 停止背景音乐
     */
    public void stopBGM() {
        if (currentBGM != null && currentBGM.isRunning()) {
            currentBGM.stop();
            currentBGM.setFramePosition(0);
        }
    }

    /**
     * 播放Boss专属背景音乐
     * @param name 音频名称
     */
    public void playBossBGM(String name) {
        // 停止普通背景音乐
        stopBGM();

        Clip clip = audioClips.get(name);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            bossBGM = clip;
        }
    }

    /**
     * 停止Boss背景音乐
     */
    public void stopBossBGM() {
        if (bossBGM != null && bossBGM.isRunning()) {
            bossBGM.stop();
            bossBGM.setFramePosition(0);
        }
    }

    /**
     * 停止所有音频
     */
    public void stopAll() {
        stopBGM();
        stopBossBGM();
        for (Clip clip : audioClips.values()) {
            if (clip.isRunning()) {
                clip.stop();
            }
        }
    }

    /**
     * 关闭所有音频资源
     */
    public void close() {
        stopAll();
        for (Clip clip : audioClips.values()) {
            clip.close();
        }
        audioClips.clear();
    }
}
