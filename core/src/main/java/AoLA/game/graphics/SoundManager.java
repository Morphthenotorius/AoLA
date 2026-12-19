package AoLA.game.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;

/** Owns background music and sound effects for the game.
 */
public class SoundManager {

    private boolean musicEnabled = true;
    private float musicVolume = 1f;
    private boolean effectsEnabled = true;
    private Music menuMusic;
    private Music gameMusic;
    private Sound omnitrixTransformSound;
    private Sound omnitrixPowerDownSound;
    private Sound omnitrixReadySound;
    private Music pauseMusic;

    private Sound keySound;
    private Sound coinSound;
    private Sound[] damageSounds;
    private Sound[] enemyHitSounds;
    private Sound victorySound;
    private Sound gameOverSound;

    /** Creates a sound manager instance.
     */
    public SoundManager() {

        menuMusic = Gdx.audio.newMusic(
            Gdx.files.internal("audio/music/menu.ogg")
        );

        damageSounds = new Sound[] {
            Gdx.audio.newSound(Gdx.files.internal("audio/sfx/damage.wav")),
            Gdx.audio.newSound(Gdx.files.internal("audio/sfx/damage_2.wav")),
            Gdx.audio.newSound(Gdx.files.internal("audio/sfx/damage_3.wav"))
        };

        omnitrixTransformSound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/omnitrix_transform.wav")
        );

        omnitrixPowerDownSound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/omnitrix_power_down.wav")
        );

        omnitrixReadySound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/omnitrix_ready.wav")
        );

        enemyHitSounds = new Sound[] {
            Gdx.audio.newSound(Gdx.files.internal("audio/sfx/enemy_hit.wav")),
            Gdx.audio.newSound(Gdx.files.internal("audio/sfx/enemy_hit_2.wav")),
            Gdx.audio.newSound(Gdx.files.internal("audio/sfx/enemy_hit_3.wav"))
        };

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

        victorySound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/victory.wav")
        );

        gameOverSound = Gdx.audio.newSound(
            Gdx.files.internal("audio/sfx/gameover.wav")
        );
    }

    /** Play game music.
     */
    public void playGameMusic() {

        menuMusic.stop();
        pauseMusic.stop();
        gameMusic.stop();
        gameMusic.setLooping(true);
        gameMusic.setVolume(musicEnabled ? 0.5f * musicVolume : 0f);
        gameMusic.play();
    }

    /** Stop game music.
     */
    public void stopGameMusic() {
        gameMusic.stop();
    }

    /** Play key sound.
     */
    public void playKeySound() {
        playWithPitch(keySound, 0.94f, 1.06f);
    }

    /** Play coin sound.
     */
    public void playCoinSound() {
        playWithPitch(coinSound, 0.93f, 1.08f);
    }

    /** Plays a random player damage sound. */
    public void playDamageSound() {
        if (effectsEnabled) {
            int random = MathUtils.random(0, damageSounds.length - 1);
            playWithPitch(damageSounds[random], 0.92f, 1.08f);
        }
    }
    /** Plays a random enemy hit sound. */
    public void playEnemyHitSound() {
        if (effectsEnabled) {
            int random = MathUtils.random(0, enemyHitSounds.length - 1);
            playWithPitch(enemyHitSounds[random], 0.90f, 1.12f);
        }
    }

    /** Plays a heavier, lower-pitched enemy hit sound for combo finishers. */
    public void playHeavyEnemyHitSound() {
        if (effectsEnabled) {
            int random = MathUtils.random(0, enemyHitSounds.length - 1);
            playWithPitch(enemyHitSounds[random], 0.72f, 0.82f);
        }
    }

    private void playWithPitch(Sound sound, float minPitch, float maxPitch) {
        if (effectsEnabled) {
            sound.play(0.5f, MathUtils.random(minPitch, maxPitch), 0f);
        }
    }
    /** Plays the transformation sound. */
    public void playOmnitrixTransformSound() {
        if (effectsEnabled) {
            omnitrixTransformSound.play(0.5f);
        }
    }

    /** Plays the sound when the transformation ends. */
    public void playOmnitrixPowerDownSound() {
        if (effectsEnabled) {
            omnitrixPowerDownSound.play(0.5f);
        }
    }

    /** Plays the sound when the Omnitrix is ready again. */
    public void playOmnitrixReadySound() {
        if (effectsEnabled) {
            omnitrixReadySound.play(0.5f);
        }
    }

    /** Play victory sound.
     */
    public void playVictorySound() {
        if (effectsEnabled) victorySound.play(0.5f);
    }

    /** Play game over sound.
     */
    public void playGameOverSound() {
        if (effectsEnabled) gameOverSound.play(0.5f);
    }

    /** Play pause music.
     */
    public void playPauseMusic() {

        gameMusic.pause();

        pauseMusic.setLooping(true);
        pauseMusic.setVolume(musicEnabled ? 0.5f * musicVolume : 0f);
        pauseMusic.play();
    }

    /** Resume game music.
     */
    public void resumeGameMusic() {

        pauseMusic.stop();
        gameMusic.play();
    }

    /** Play menu music.
     */
    public void playMenuMusic() {

        gameMusic.stop();
        pauseMusic.stop();

        menuMusic.setLooping(true);
        menuMusic.setVolume(musicEnabled ? 0.5f * musicVolume : 0f);
        menuMusic.play();
    }

    /** Stop menu music.
     */
    public void stopMenuMusic() {
        menuMusic.stop();
    }

    /** Enables or mutes all background music while preserving the current track.
     * @param enabled whether music is enabled
     */
    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
        float volume = enabled ? 0.5f * musicVolume : 0f;
        menuMusic.setVolume(volume);
        gameMusic.setVolume(volume);
        pauseMusic.setVolume(volume);
    }

    /** Changes the music level from 0 (silent) to 1 (full).
     * @param volume requested music level
     */
    public void setMusicVolume(float volume) {
        musicVolume = Math.max(0f, Math.min(1f, volume));
        setMusicEnabled(musicVolume > 0f);
    }

    /** Returns the selected music level.
     * @return music level between zero and one
     */
    public float getMusicVolume() { return musicVolume; }

    /** Enables or mutes sound effects.
     * @param enabled whether effects are enabled
     */
    public void setEffectsEnabled(boolean enabled) {
        effectsEnabled = enabled;
        if (!enabled) {
            keySound.stop();
            coinSound.stop();
            omnitrixTransformSound.stop();
            omnitrixPowerDownSound.stop();
            omnitrixReadySound.stop();
            for (Sound sound : damageSounds) {sound.stop();}
            for (Sound sound : enemyHitSounds) {sound.stop();}
            victorySound.stop();
            gameOverSound.stop();
        }
    }

    /** Checks whether music enabled.
     * @return true when music is enabled
     */
    public boolean isMusicEnabled() { return musicEnabled; }
    /** Checks whether effects enabled.
     * @return true when sound effects are enabled
     */
    public boolean isEffectsEnabled() { return effectsEnabled; }

    /** Dispose.
     */
    public void dispose() {

        menuMusic.dispose();
        omnitrixTransformSound.dispose();
        omnitrixPowerDownSound.dispose();
        omnitrixReadySound.dispose();
        gameMusic.dispose();
        pauseMusic.dispose();
        for (Sound sound : damageSounds) {sound.dispose();}
        for (Sound sound : enemyHitSounds) {sound.dispose();}
        keySound.dispose();
        coinSound.dispose();
        victorySound.dispose();
        gameOverSound.dispose();
    }
}
