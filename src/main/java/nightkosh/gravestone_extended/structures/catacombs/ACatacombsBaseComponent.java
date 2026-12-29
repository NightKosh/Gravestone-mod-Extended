package nightkosh.gravestone_extended.structures.catacombs;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public abstract class ACatacombsBaseComponent {

    protected int xLength;
    protected int height;
    protected int zLength;

    public static final float WEB_GENERATION_CHANCE = 0.05F;

    protected int level = 0;

    public int getHeight() {
        return height;
    }

    public static enum ComponentSide {
        FRONT,
        LEFT,
        RIGHT
    }

    public static enum PassageState {
        OPEN,
        CLOSED,
        CONNECTED
    }

}
