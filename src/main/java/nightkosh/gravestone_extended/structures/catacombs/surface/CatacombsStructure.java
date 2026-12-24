package nightkosh.gravestone_extended.structures.catacombs.surface;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import nightkosh.gravestone_extended.structures.catacombs.CatacombsUnderground;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import nightkosh.gravestone_extended.core.GSEFeatures;
import nightkosh.gravestone_extended.core.GSEConfigs;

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
        int floor;
        if (context.heightAccessor() instanceof ServerLevel) {
            // /place structure bypasses the natural site restrictions.
            floor = averageFloor(context, x, z);
        } else {
            var site = CatacombsSites.naturalFloor(context);
            if (site.isEmpty()) {
                return Optional.empty();
            }
            floor = site.getAsInt();
        }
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
            if (GSEConfigs.GENERATE_CATACOMBS_GRAVEYARD.get()) {
                builder.addPiece(new GraveYard(x, mausoleum.getBoundingBox().minY(), z, direction));
            }
        }));
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager manager, ChunkGenerator generator,
                           RandomSource random, BoundingBox bounds, ChunkPos chunk, PiecesContainer pieces) {
        // Only the chunk containing the portal's lower corner owns the underground complex.
        for (var piece : pieces.pieces()) {
            if (piece instanceof MausoleumPortal hall) {
                var corner = hall.portalCorner();
                if (bounds.isInside(corner) && hall.getOrientation() != null) {
                    CatacombsUnderground.build(level.getLevel(), corner, hall.getOrientation());
                }
            }
        }
    }

    // TODO Revisit slopes and flooding across the 90 x 90 graveyard.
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
