package nightkosh.gravestone_extended.core;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.common.SoundActions;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class GSEFluidTypes {

    public static Fluid.Properties blightwaterProperties() {
        return Fluid.Properties.of()
                .descriptionId("block.gravestone_extended.blightwater")
                .bucketItem(GSEItems.BLIGHTWATER_BUCKET.key())
                .fallDistanceMultiplier(0)
                .drag(0.8F)
                .fogType(FogType.WATER)
                .useCameraPositionForFogDetection()
                .pathfindable()
                .lightEmission(1)
                .canDrown(true)
                .canHydrate(false)
                .canExtinguish(true)
                .supportsBoating(true)
                .soundEvent(SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH);
    }

}
