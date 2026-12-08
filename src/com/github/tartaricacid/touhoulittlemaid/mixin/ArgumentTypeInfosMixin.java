package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.command.arguments.HandleTypeArgument;
import com.github.tartaricacid.touhoulittlemaid.init.InitCommand;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 原版 ArgumentTypeInfos.BY_CLASS 只在 bootstrap 时缓存内置参数类型，
 * 模组后注册的 ArgumentTypeInfo 不会进入该缓存，导致服务端同步命令树时
 * 抛出 "Unrecognized argument type"。这里为 TLM 的自定义参数类型做回退映射。
 */
@Mixin(ArgumentTypeInfos.class)
public class ArgumentTypeInfosMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "byClass", at = @At("HEAD"), cancellable = true)
    private static void tlm$byClass(ArgumentType<?> argument, CallbackInfoReturnable<ArgumentTypeInfo<?, ?>> cir) {
        if (argument instanceof HandleTypeArgument) {
            ArgumentTypeInfo<?, ?> info = InitCommand.MAID_HANDLE_TYPES.get();
            if (info != null) {
                cir.setReturnValue((ArgumentTypeInfo<ArgumentType<?>, ?>) info);
            }
        }
    }
}
