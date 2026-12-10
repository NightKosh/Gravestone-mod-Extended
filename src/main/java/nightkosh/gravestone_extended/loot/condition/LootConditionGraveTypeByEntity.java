package nightkosh.gravestone_extended.loot.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import nightkosh.gravestone.helper.GraveGenerationHelper.EnumGraveTypeByEntity;
import nightkosh.gravestone_extended.loot.LootContextGrave;

import java.util.Set;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record LootConditionGraveTypeByEntity(EnumGraveTypeByEntity value) implements LootItemCondition.ContextUser {
    public static final MapCodec<LootConditionGraveTypeByEntity> CODEC = LootContextGrave.enumCodec(EnumGraveTypeByEntity.values())
            .fieldOf("value")
            .xmap(LootConditionGraveTypeByEntity::new, LootConditionGraveTypeByEntity::value);

    @Override
    public MapCodec<LootConditionGraveTypeByEntity> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextGrave.KEY);
    }

    @Override
    public boolean test(LootContext context) {
        var grave = context.getOptional(LootContextGrave.KEY);
        return grave != null && grave.entityType() == value;
    }

    @Override
    public void validate(ValidationContext context) {
        if (!context.contextKeySet()
                .allowed()
                .contains(LootContextGrave.KEY)) {
            context.reportProblem(new ValidationContext.ParametersNotProvidedProblem(requiredContextParams()));
        }
    }

}
