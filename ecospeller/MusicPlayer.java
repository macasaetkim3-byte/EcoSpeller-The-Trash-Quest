package ecospeller;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

// ===================================================
// background music
// wav files in the "sounds" package
//
//   MENU = main menu until the final results
//   GAME = only while playing level 1
//
// usage: MusicPlayer.play(MusicPlayer.Track.MENU);
//        MusicPlayer.play(MusicPlayer.Track.GAME);
// =================================================

public final class MusicPlayer {

    public enum Track {
        // music file paths
        MENU("/sounds/menu_music.wav"),
        GAME("/sounds/game_music.wav");

        private final String path;

        Track(String path) {
            this.path = path;
        }
    }

    // music volume, 0.0 = silent, 1.0 = full
    private static final float VOLUME = 0.6f;

    // tracks that are already loaded
    private static final Map<Track, Clip> clips =
            new EnumMap<>(Track.class);

    private static final Object loadLock = new Object();

    // the track we want playing right now
    private static Track wanted = null;

    private static Clip playing = null;

    private static boolean muted = false;

    private MusicPlayer() {
    }

    // ==============
    // play a track (loops forever)
    // loads in the background so the game doesn't freeze
    // ==============

    public static void play(Track track) {

        synchronized (MusicPlayer.class) {

            // already playing this one
            if (track == wanted) {
                return;
            }

            wanted = track;

            stopPlaying();
        }

        Thread thread = new Thread(
                () -> startTrack(track),
                "music-loader"
        );

        thread.setDaemon(true);

        thread.start();
    }

    private static void startTrack(Track track) {

        Clip clip = getClip(track);

        synchronized (MusicPlayer.class) {

            // player already switched to another track while this was loading
            if (clip == null || track != wanted) {
                return;
            }

            stopPlaying();

            clip.setFramePosition(0);

            playing = clip;

            if (!muted) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    // ==============
    // stop / mute
    // ==============

    public static void stop() {

        synchronized (MusicPlayer.class) {

            wanted = null;

            stopPlaying();
        }
    }

    public static void setMuted(boolean value) {

        synchronized (MusicPlayer.class) {

            muted = value;

            if (playing != null) {

                if (muted) {

                    playing.stop();

                } else {

                    playing.loop(Clip.LOOP_CONTINUOUSLY);
                }
            }
        }
    }

    public static boolean isMuted() {

        synchronized (MusicPlayer.class) {
            return muted;
        }
    }

    // loads both tracks when the game opens so they start instantly later
    public static void preload() {

        Thread thread = new Thread(() -> {

            for (Track track : Track.values()) {
                getClip(track);
            }

        }, "music-preload");

        thread.setDaemon(true);

        thread.start();
    }

    // ==============
    // internal stuff
    // ==============

    private static void stopPlaying() {

        if (playing != null) {

            playing.stop();

            playing = null;
        }
    }

    private static Clip getClip(Track track) {

        // lock so the same track isn't loaded twice
        synchronized (loadLock) {

            Clip clip;

            synchronized (MusicPlayer.class) {
                clip = clips.get(track);
            }

            if (clip != null) {
                return clip;
            }

            clip = loadClip(track);

            if (clip != null) {

                synchronized (MusicPlayer.class) {
                    clips.put(track, clip);
                }
            }

            return clip;
        }
    }

    private static Clip loadClip(Track track) {

        URL url = MusicPlayer.class.getResource(track.path);

        if (url == null) {

            System.out.println("MUSIC NOT FOUND: " + track.path);

            return null;
        }

        try (InputStream in = new BufferedInputStream(url.openStream());
             AudioInputStream audio = AudioSystem.getAudioInputStream(in)) {

            Clip clip = AudioSystem.getClip();

            clip.open(audio);

            setVolume(clip);

            System.out.println("MUSIC LOADED: " + track.path);

            return clip;

        } catch (Exception e) {

            System.out.println(
                    "MUSIC ERROR (" + track.path + "): " + e.getMessage()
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

            // ignore, the music just plays at normal volume
        }
    }
}