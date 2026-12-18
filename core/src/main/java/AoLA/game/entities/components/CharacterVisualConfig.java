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
            1f,
            0f,
            0.92f,
            4f
        );
    }

    public static CharacterVisualConfig alien(String spritePath) {
        String base = spritePath.substring(0, spritePath.lastIndexOf('.'));
        return new CharacterVisualConfig(
            spritePath,
            base + "_idle.png",
            base + "_hurt.png",
            spritePath.replace("Akber_V/", "hud/portraits/"),
            0.90f,
            4f,
            1f,
            0f
        );
    }
}
