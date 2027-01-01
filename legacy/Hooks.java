package seedlens.mixins;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import seedlens.SeedLens;

@Mixin(value=class_1600.class,remap=false)
abstract class Ticks {
 @Inject(method="method_2954()V",at=@At("TAIL"),remap=false)
 private void seedlens$tick(CallbackInfo ci){ SeedLens.tick(); }
}
@Mixin(value=class_371.class,remap=false)
abstract class Hud {
 @Inject(method="method_9420(F)V",at=@At("TAIL"),remap=false)
 private void seedlens$hud(float delta,CallbackInfo ci){ SeedLens.drawHud(); }
}
