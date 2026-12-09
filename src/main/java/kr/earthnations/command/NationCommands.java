package kr.earthnations.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import kr.chaea.earthnations.data.Nation;
import kr.chaea.earthnations.data.NationStore;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.time.Instant;
import java.util.Locale;
import java.util.Map;

public final class NationCommands {
    private NationCommands() { }

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("nation")
                .then(Commands.literal("create")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(context -> create(context.getSource(), StringArgumentType.getString(context, "name")))))
                .then(Commands.literal("list")
                        .executes(context -> list(context.getSource())))
                .then(Commands.literal("info")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(context -> info(context.getSource(), StringArgumentType.getString(context, "name")))))
                .then(Commands.literal("help")
                        .executes(context -> help(context.getSource()))));
    }

    private static int create(CommandSourceStack source, String name) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        String cleanName = name.trim();
        if (cleanName.length() < 2 || cleanName.length() > 24) {
            source.sendFailure(Component.literal("국가 이름은 2~24자여야 합니다."));
            return 0;
        }

        Map<String, Nation> nations = NationStore.load(source.getServer());
        String key = normalize(cleanName);
        if (nations.containsKey(key)) {
            source.sendFailure(Component.literal("이미 존재하는 국가입니다: " + cleanName));
            return 0;
        }

        Nation nation = new Nation(cleanName, player.getGameProfile().getName(), Instant.now().toString());
        nations.put(key, nation);
        NationStore.save(source.getServer(), nations);
        source.sendSuccess(() -> Component.literal("국가 '" + cleanName + "'을(를) 창설했습니다."), false);
        return 1;
    }

    private static int list(CommandSourceStack source) {
        Map<String, Nation> nations = NationStore.load(source.getServer());
        source.sendSuccess(() -> Component.literal("===== Earth Nations: 국가 목록 (" + nations.size() + ") ====="), false);
        if (nations.isEmpty()) {
            source.sendSuccess(() -> Component.literal("아직 창설된 국가가 없습니다. /nation create <이름> 으로 국가를 만드세요."), false);
            return 1;
        }
        nations.values().forEach(nation -> source.sendSuccess(
                () -> Component.literal("• " + nation.name + " | 지도자: " + nation.leader + " | 인원: " + nation.members.size()), false));
        return nations.size();
    }

    private static int info(CommandSourceStack source, String name) {
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = nations.get(normalize(name));
        if (nation == null) {
            source.sendFailure(Component.literal("국가를 찾을 수 없습니다: " + name));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("===== " + nation.name + " ====="), false);
        source.sendSuccess(() -> Component.literal("지도자: " + nation.leader), false);
        source.sendSuccess(() -> Component.literal("창설일: " + nation.foundedAt), false);
        source.sendSuccess(() -> Component.literal("구성원: " + String.join(", ", nation.members)), false);
        return 1;
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("===== Earth Nations 명령어 ====="), false);
        source.sendSuccess(() -> Component.literal("/nation create <이름> - 국가 창설"), false);
        source.sendSuccess(() -> Component.literal("/nation list - 국가 목록"), false);
        source.sendSuccess(() -> Component.literal("/nation info <이름> - 국가 정보"), false);
        source.sendSuccess(() -> Component.literal("/nation help - 도움말"), false);
        return 1;
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
