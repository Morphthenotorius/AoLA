package AoLA.game.entities.components;

/** Sprite asset paths and rendering offsets for a playable character. */
public class CharacterVisualConfig {
    public final String walkSheetPath;
    public final String idleSheetPath;
    public final String hurtSheetPath;
    public final String portraitPath;
    public final float idleScale;
    public final float idleYOffset;
    public final float attackScale;
    public final float attackYOffset;

    public CharacterVisualConfig(
        String walkSheetPath,
        String idleSheetPath,
        String hurtSheetPath,
        String portraitPath,
        float idleScale,
        float idleYOffset,
        float attackScale,
        float attackYOffset
    ) {
        this.walkSheetPath = walkSheetPath;
        this.idleSheetPath = idleSheetPath;
        this.hurtSheetPath = hurtSheetPath;
        this.portraitPath = portraitPath;
        this.idleScale = idleScale;
        this.idleYOffset = idleYOffset;
        this.attackScale = attackScale;
        this.attackYOffset = attackYOffset;
    }

    public static CharacterVisualConfig akber() {
        return new CharacterVisualConfig(
            "Akber_V/Akber_V.png",
            "Akber_V/Akber_V_idle.png",
            "Akber_V/Akber_V_hurt.png",
            "hud/portraits/Akber_V.png",
            1.06f,
            -3f,
            0.92f,
            4f
        );
    }

    public static CharacterVisualConfig alien(String spritePath) {
        String base = spritePath.substring(0, spritePath.lastIndexOf('.'));
        String portraitPath = spritePath.replace("Akber_V/", "hud/portraits/");

        float idleScale = 1f;
        float idleYOffset = 0f;
        float attackScale = 1f;
        float attackYOffset = 0f;

        if (spritePath.contains("Embercore")) {
            idleScale = 1.08f;
            idleYOffset = 0f;
            attackScale = 1.12f;
            attackYOffset = 0f;
        } else if (spritePath.contains("Howlstrike")) {
            idleScale = 0.98f;
            idleYOffset = 0f;
            attackScale = 0.93f;
            attackYOffset = 2f;
        } else if (spritePath.contains("Rushclaw")) {
            idleScale = 0.91f;
            idleYOffset = 3f;
            attackScale = 0.90f;
            attackYOffset = 3f;
        } else if (spritePath.contains("Fangrage")) {
            idleScale = 0.93f;
            idleYOffset = 2f;
            attackScale = 0.94f;
            attackYOffset = 2f;
        } else if (spritePath.contains("AlphaAlien")) {
            idleScale = 1f;
            idleYOffset = 0f;
            attackScale = 1f;
            attackYOffset = 0f;
        }

        return new CharacterVisualConfig(
            spritePath,
            base + "_idle.png",
            base + "_hurt.png",
            portraitPath,
            idleScale,
            idleYOffset,
            attackScale,
            attackYOffset
        );
    }
}
