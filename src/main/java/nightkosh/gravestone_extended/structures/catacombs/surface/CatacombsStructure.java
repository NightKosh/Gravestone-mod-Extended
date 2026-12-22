package nightkosh.gravestone_extended.structures.catacombs.surface;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import nightkosh.gravestone_extended.core.GSEFeatures;

public final class CatacombsStructure extends Structure {
    public static final MapCodec<CatacombsStructure> CODEC = simpleCodec(CatacombsStructure::new);
    static final int SIZE = 14;

    public CatacombsStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        var direction = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        var chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX() - SIZE / 2;
        int z = chunk.getMiddleBlockZ() - SIZE / 2;
        int floor = averageFloor(context, x, z);
        var entrance = new BlockPos(x, floor, z)
                .relative(direction.getOpposite(), SIZE);
        var mausoleum = new Mausoleum(x, floor, z, direction);
        var stairs = mausoleum.descent(context.random());
        var hall = stairs.portalHall();
        // Keep the entire hall in bounds when manually placing in shallow flat worlds.
        var world = context.heightAccessor();
        int lift = Math.max(0, world.getMinY() - hall.getBoundingBox()
                .minY());
        int entranceFloor = Math.max(averageFloor(context, entrance.getX(), entrance.getZ()), hall.bridgeY() + 1);
        var approach = new MausoleumEntrance(entrance.getX(), entranceFloor, entrance.getZ(), direction);
        if (lift > 0) {
            mausoleum.move(0, lift, 0);
            stairs.move(0, lift, 0);
            hall.move(0, lift, 0);
            approach.move(0, lift, 0);
            floor += lift;
        }
        if (mausoleum.getBoundingBox()
                .maxY() > world.getMaxY() || approach.getBoundingBox()
                .maxY() > world.getMaxY()) {
            return Optional.empty();
        }
        return Optional.of(new GenerationStub(new BlockPos(x, floor, z), builder -> {
            builder.addPiece(mausoleum);
            builder.addPiece(stairs);
            builder.addPiece(hall);
            builder.addPiece(approach);
        }));
    }

    // TODO Revisit slopes and flooding when the full 90 x 90 graveyard is restored.
    private static int averageFloor(GenerationContext context, int west, int north) {
        var generator = context.chunkGenerator();
        int total = 0;
        for (int x = west; x < west + SIZE; x++) {
            for (int z = north; z < north + SIZE; z++) {
                int surface = generator.getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(), context.randomState());
                total += Math.max(surface, generator.getSeaLevel() + 1);
            }
        }
        return total / (SIZE * SIZE) - 1;
    }

    @Override
    public StructureType<?> type() {
        return GSEFeatures.CATACOMBS.get();
    }
}
