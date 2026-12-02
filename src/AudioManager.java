import Global.Configuration;
import java.io.BufferedInputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

final class AudioManager implements AutoCloseable {
    private final Map<String, Clip> clips = new HashMap<>();
    private boolean enabled = true;
    private boolean available = true;
    private boolean playing;

    boolean enabled() {
        return enabled;
    }

    void toggle() {
        enabled = !enabled;
        setPlaying(playing);
        if (!enabled) {
            for (Clip clip : clips.values()) {
                clip.stop();
            }
        }
    }

    void setPlaying(boolean playing) {
        this.playing = playing;
        Clip music = playing && enabled ? clip("music") : clips.get("music");
        if (music == null) {
            return;
        }
        if (playing && enabled && !music.isRunning()) {
            music.loop(Clip.LOOP_CONTINUOUSLY);
        } else if (!playing || !enabled) {
            music.stop();
        }
    }

    void play(String effect) {
        if (!enabled) {
            return;
        }
        Clip clip = clip(effect);
        if (clip != null) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    private Clip clip(String name) {
        if (!available) {
            return null;
        }
        Clip cached = clips.get(name);
        if (cached != null) {
            return cached;
        }
        Clip opened = null;
        try (AudioInputStream input = AudioSystem.getAudioInputStream(
                new BufferedInputStream(Configuration.charge("audio/" + name + ".wav")))) {
            opened = AudioSystem.getClip();
            opened.open(input);
            clips.put(name, opened);
            return opened;
        } catch (Exception e) {
            if (opened != null) {
                opened.close();
            }
            available = false;
            close();
            return null;
        }
    }

    @Override
    public void close() {
        for (Clip clip : clips.values()) {
            clip.close();
        }
        clips.clear();
    }
}
