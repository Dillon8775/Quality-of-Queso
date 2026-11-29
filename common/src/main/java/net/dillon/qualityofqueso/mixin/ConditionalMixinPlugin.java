package net.dillon.qualityofqueso.mixin;

import net.dillon.dillonlib.mixinplugin.BasicConditionalMixinPlugin;
import net.dillon.qualityofqueso.util.QualityOfQuesoMixinPlugin;

public class ConditionalMixinPlugin extends BasicConditionalMixinPlugin {

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !(new QualityOfQuesoMixinPlugin().shouldNotApply(targetClassName, mixinClassName));
    }
}