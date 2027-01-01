package vectorwing.farmersdelight.compat.protocol;

/**
 * Immutable connection result produced during CONFIGURATION. It is copied to
 * the play listener once and is never recalculated after the connection enters
 * PLAY.
 */
public record VisualProfileSession(
        ClientCapabilitiesPayload capabilities,
        VisualProfile profile,
        boolean polymerPackLoaded
) {
    public static VisualProfileSession vanilla() {
        return new VisualProfileSession(null, VisualProfile.VANILLA, false);
    }
}
