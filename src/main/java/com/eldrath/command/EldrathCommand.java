package com.eldrath.command;

import com.eldrath.net.NetServer;
import com.eldrath.rpg.*;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** /eldrath reset | level <n> | xp <n> | points <n> | info  (somente operadores). */
public final class EldrathCommand {
    private EldrathCommand() {}

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                CommandManager.literal("eldrath").requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.literal("reset").executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            RpgEvents.profile(p).resetAll();
                            RpgEvents.apply(p);
                            RpgEvents.save(p);
                            NetServer.sync(p);
                            ctx.getSource().sendFeedback(() -> Text.translatable("cmd.eldrath.reset"), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("level").then(CommandManager.argument("n", IntegerArgumentType.integer(1, RpgMath.MAX_LEVEL)).executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            PlayerProfile pr = RpgEvents.profile(p);
                            if (!pr.created) { ctx.getSource().sendFeedback(() -> Text.translatable("msg.eldrath.no_character"), false); return 0; }
                            int n = IntegerArgumentType.getInteger(ctx, "n");
                            pr.level = n; pr.xp = 0;
                            pr.points = RpgMath.pointsEarned(n);
                            for (int a : pr.alloc) pr.points -= a;
                            if (pr.points < 0) { pr.alloc = new int[Attr.COUNT]; pr.points = RpgMath.pointsEarned(n); }
                            RpgEvents.apply(p); RpgEvents.save(p); NetServer.sync(p);
                            ctx.getSource().sendFeedback(() -> Text.translatable("cmd.eldrath.level", n), false);
                            return 1;
                        })))
                        .then(CommandManager.literal("xp").then(CommandManager.argument("n", IntegerArgumentType.integer(1, 1000000)).executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            RpgEvents.grantXp(p, IntegerArgumentType.getInteger(ctx, "n"));
                            return 1;
                        })))
                        .then(CommandManager.literal("points").then(CommandManager.argument("n", IntegerArgumentType.integer(1, 1000)).executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            PlayerProfile pr = RpgEvents.profile(p);
                            pr.points += IntegerArgumentType.getInteger(ctx, "n");
                            RpgEvents.save(p); NetServer.sync(p);
                            return 1;
                        })))
                        .then(CommandManager.literal("info").executes(ctx -> {
                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                            PlayerProfile pr = RpgEvents.profile(p);
                            ctx.getSource().sendFeedback(() -> Text.literal(pr.created ? pr.name + " | Nv " + pr.level + " | " + pr.race() + " " + pr.cls() + " | XP " + pr.xp + "/" + RpgMath.xpForNext(pr.level) : "(sem personagem)"), false);
                            return 1;
                        }))));
    }
}
