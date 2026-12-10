package nightkosh.gravestone_extended.loot.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import nightkosh.gravestone_extended.helper.GraveInventoryHelper.GraveContentType;
import nightkosh.gravestone_extended.loot.LootContextGrave;

import java.util.Set;

/**
 * Gravestone mod - Extended
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public record LootConditionGraveContentType(GraveContentType value) implements LootItemCondition.ContextUser {
    public static final MapCodec<LootConditionGraveContentType> CODEC = LootContextGrave.enumCodec(GraveContentType.values())
            .fieldOf("value")
            .xmap(LootConditionGraveContentType::new, LootConditionGraveContentType::value);

    @Override
    public MapCodec<LootConditionGraveContentType> codec() {
        return CODEC;
    }

    @Override
    public Set<ContextKey<?>> requiredContextParams() {
        return Set.of(LootContextGrave.KEY);
    }

    @Override
    public boolean test(LootContext context) {
        var grave = context.getOptional(LootContextGrave.KEY);
        return grave != null && grave.contentType() == value;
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
