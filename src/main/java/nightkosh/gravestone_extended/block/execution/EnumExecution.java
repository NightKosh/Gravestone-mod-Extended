package nightkosh.gravestone_extended.block.execution;

import net.minecraft.util.StringRepresentable;
import nightkosh.gravestone_extended.block.execution.ExecutionPartBlock.Part;

import java.util.List;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public enum EnumExecution implements StringRepresentable {
    GALLOWS("gallows", Part.MIDDLE, Part.TOP, Part.FRONT, Part.FRONT_MIDDLE, Part.FRONT_TOP),
    GIBBET("gibbet", Part.MIDDLE, Part.TOP, Part.FRONT, Part.FRONT_MIDDLE, Part.FRONT_TOP),
    STOCKS("stocks", Part.MIDDLE, Part.LEFT, Part.RIGHT, Part.LEFT_TOP, Part.RIGHT_TOP),
    BURNING_STAKE("burning_stake", Part.MIDDLE, Part.TOP);

    private final String path;
    public final List<Part> parts;

    EnumExecution(String path, Part... parts) {
        this.path = path;
        this.parts = List.of(parts);
    }

    @Override
    public String getSerializedName() {
        return path;
    }
}
