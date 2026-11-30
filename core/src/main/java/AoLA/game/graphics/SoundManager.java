package AoLA.game.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class SoundManager {

    private boolean musicEnabled = true;
    private boolean effectsEnabled = true;
    private Music menuMusic;
    private Music gameMusic;
    private Music pauseMusic;

    private Sound keySound;
    private Sound coinSound;
    private Sound damageSound;
    private Sound victorySound;
    private Sound gameOverSound;

    public SoundManager() {

        menuMusic = Gdx.audio.newMusic(
            Gdx.files.internal("audio/music/menu.ogg")
        );

        gameMusic = Gdx.audio.newMusic(
            Gdx.files.internal("audio/music/gameplay.ogg")
        );

        pauseMusic = Gdx.audio.newMusic(
            Gdx.files.internal("audio/music/pause.ogg")
        );

        keySound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/key.wav")
        );

        coinSound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/coin.wav")
        );

        damageSound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/damage.wav")
        );

        victorySound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/victory.wav")
        );

        gameOverSound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/gameover.wav")
        );
    }

    public void playGameMusic() {

        menuMusic.stop();

        gameMusic.setLooping(true);
        gameMusic.setVolume(musicEnabled ? 0.5f : 0f);
        gameMusic.play();
    }

    public void stopGameMusic() {
        gameMusic.stop();
    }

    public void playKeySound() {
        if (effectsEnabled) keySound.play(0.5f);
    }

    public void playCoinSound() {
        if (effectsEnabled) coinSound.play(0.5f);
    }

    public void playDamageSound() {
        if (effectsEnabled) damageSound.play(0.5f);
    }

    public void playVictorySound() {
        if (effectsEnabled) victorySound.play(0.5f);
    }

    public void playGameOverSound() {
        if (effectsEnabled) gameOverSound.play(0.5f);
    }

    public void playPauseMusic() {

        gameMusic.pause();

        pauseMusic.setLooping(true);
        pauseMusic.setVolume(musicEnabled ? 0.5f : 0f);
        pauseMusic.play();
    }

    public void resumeGameMusic() {

        pauseMusic.stop();
        gameMusic.play();
    }

    public void playMenuMusic() {

        gameMusic.stop();
        pauseMusic.stop();

        menuMusic.setLooping(true);
        menuMusic.setVolume(musicEnabled ? 0.5f : 0f);
        menuMusic.play();
    }

    public void stopMenuMusic() {
        menuMusic.stop();
    }

    /** Enables or mutes all background music while preserving the current track. */
    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
        float volume = enabled ? 0.5f : 0f;
        menuMusic.setVolume(volume);
        gameMusic.setVolume(volume);
        pauseMusic.setVolume(volume);
    }

    /** Enables or mutes sound effects. */
    public void setEffectsEnabled(boolean enabled) {
        effectsEnabled = enabled;
        if (!enabled) {
            keySound.stop();
            coinSound.stop();
            damageSound.stop();
            victorySound.stop();
            gameOverSound.stop();
        }
    }

    public boolean isMusicEnabled() { return musicEnabled; }
    public boolean isEffectsEnabled() { return effectsEnabled; }

    public void dispose() {

        menuMusic.dispose();
        gameMusic.dispose();
        pauseMusic.dispose();

        keySound.dispose();
        coinSound.dispose();
        damageSound.dispose();
        victorySound.dispose();
        gameOverSound.dispose();
    }
}
