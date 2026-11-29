package ecospeller;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SoundEffects {

    // sounds that get loaded early so there's no delay when they play
    // (file names without ".wav")
    private static final String[] SOUND_NAMES = {
        "collect",
        "jump",
        "hurt",
        "hearts_gone",
        "win",
        "countdown",
        "correct",
        "wrong"
    };

    // sfx volume, 0.0 = silent, 1.0 = full
    private static final float VOLUME = 0.8f;

    private static final Map<String, Clip> clips = new HashMap<>();

    // sounds that failed to load, so we don't keep retrying them
    private static final Set<String> failed = new HashSet<>();

    private static final Object loadLock = new Object();

    private SoundEffects() {
    }

    // ==============
    // play one sound
    // ==============

    public static void play(String name) {

        Clip clip;

        synchronized (SoundEffects.class) {
            clip = clips.get(name);
        }

        if (clip != null) {

            start(clip);

            return;
        }

        synchronized (SoundEffects.class) {

            if (failed.contains(name)) {
                return;
            }
        }

        // not loaded yet, load it in the background then play
        Thread thread = new Thread(() -> {

            Clip loaded = getClip(name);

            if (loaded != null) {
                start(loaded);
            }

        }, "sfx-" + name);

        thread.setDaemon(true);

        thread.start();
    }

    // ==============
    // preload
    // loads all the sounds early in the background
    // ==============

    public static void preload() {

        Thread thread = new Thread(() -> {

            for (String name : SOUND_NAMES) {
                getClip(name);
            }

        }, "sfx-preload");

        thread.setDaemon(true);

        thread.start();
    }

    // ==============
    // internal stuff
    // ==============

    private static void start(Clip clip) {

        synchronized (clip) {

            // restart from the beginning if it's still playing
            if (clip.isRunning()) {
                clip.stop();
            }

            clip.setFramePosition(0);

            clip.start();
        }
    }

    private static Clip getClip(String name) {

        // lock so two threads don't load the same sound at once
        synchronized (loadLock) {

            synchronized (SoundEffects.class) {

                Clip existing = clips.get(name);

                if (existing != null) {
                    return existing;
                }

                if (failed.contains(name)) {
                    return null;
                }
            }

            Clip clip = loadClip(name);

            synchronized (SoundEffects.class) {

                if (clip != null) {

                    clips.put(name, clip);

                } else {

                    failed.add(name);
                }
            }

            return clip;
        }
    }

    private static Clip loadClip(String name) {

        // sounds live in src/sounds
        String path = "/sounds/" + name + ".wav";

        URL url = SoundEffects.class.getResource(path);

        if (url == null) {

            System.out.println("SOUND NOT FOUND: " + path);

            return null;
        }

        try (InputStream in = new BufferedInputStream(url.openStream());
             AudioInputStream audio = AudioSystem.getAudioInputStream(in)) {

            Clip clip = AudioSystem.getClip();

            clip.open(audio);

            setVolume(clip);

            System.out.println("SOUND LOADED: " + path);

            return clip;

        } catch (Exception e) {

            System.out.println(
                    "SOUND ERROR (" + path + "): " + e.getMessage()
                    + " - use a 16-bit PCM WAV file."
            );

            return null;
        }
    }

    private static void setVolume(Clip clip) {

        try {

            // some systems don't support volume control, just skip it
            if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                return;
            }

            FloatControl gain = (FloatControl)
                    clip.getControl(FloatControl.Type.MASTER_GAIN);

            // volume (0 to 1) -> decibels
            float db = (float) (20.0 * Math.log10(Math.max(VOLUME, 0.0001f)));

            // keep it inside what the clip supports
            db = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));

            gain.setValue(db);

        } catch (Exception e) {

            // ignore, the sound just plays at normal volume
        }
    }
}