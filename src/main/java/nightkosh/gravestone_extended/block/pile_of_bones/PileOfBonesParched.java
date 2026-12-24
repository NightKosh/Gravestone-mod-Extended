package nightkosh.gravestone_extended.block.pile_of_bones;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import nightkosh.gravestone_extended.core.GSEBlocks;

import static nightkosh.gravestone_extended.core.compatibility.WitheredLandsCompatibility.PARCHED_CRAWLER;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class PileOfBonesParched extends APileOfBonesCrawler {

    public PileOfBonesParched(Properties properties) {
        super(properties);
    }

    public PileOfBonesParched() {
        this(Properties.of()
                .instrument(NoteBlockInstrument.XYLOPHONE)
                .setId(GSEBlocks.PILE_OF_BONES_SKULL_PARCHED_RK)
                .sound(BlockSoundSets.BONE_BLOCK)
                .noCollision()
                .pushReaction(PushReaction.POPPED)
                .strength(0.1F, 0));
    }

    @Override
    public Identifier getCrawler() {
        return PARCHED_CRAWLER;
    }

}
