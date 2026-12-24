package com.teamvisuals;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Свои конфиги: .minecraft/teamvisuals_cfg/name.cfg
 * Команды в чате: .cfg save|load|delete имя, .cfg list, .cfg folder
 */
public final class Configs {

    private static File dir() {
        File d = FabricLoader.getInstance().getGameDir().resolve("teamvisuals_cfg").toFile();
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static String clean(String name) { return name.replaceAll("[^A-Za-z0-9_\\-]", ""); }

    private static File file(String name) { return new File(dir(), clean(name) + ".cfg"); }

    public static List<String> names() {
        TreeSet<String> names = new TreeSet<>();
        File[] files = dir().listFiles();
        if (files != null) {
            for (File f : files) if (f.getName().endsWith(".cfg")) names.add(f.getName().substring(0, f.getName().length() - 4));
        }
        return new ArrayList<>(names);
    }

    public static boolean delete(String name) { return file(name).exists() && file(name).delete(); }

    public static boolean save(String name) {
        StringBuilder text = new StringBuilder("# TeamClient config\n");
        for (Map.Entry<String, Integer> e : Config.all().entrySet()) {
            if (!e.getKey().startsWith("orig")) text.append(e.getKey()).append('=').append(e.getValue()).append('\n');
        }
        try {
            Files.writeString(file(name).toPath(), text.toString(), StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean load(String name) {
        if (!file(name).exists()) return false;
        try {
            for (String line : Files.readAllLines(file(name).toPath(), StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (line.startsWith("#") || eq < 1) continue;
                String key = line.substring(0, eq).trim();
                if (!Config.has(key) || key.startsWith("orig") || key.equals("distortion") || key.equals("packState")) continue;
                try {
                    Config.set(key, Integer.parseInt(line.substring(eq + 1).trim()));
                } catch (NumberFormatException ignored) {
                }
            }
            Config.save();
            Packs.apply();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** true, если сообщение было командой .cfg и в чат его отправлять не надо */
    public static boolean command(String message) {
        String[] args = message.trim().split("\\s+");
        if (!args[0].equalsIgnoreCase(".cfg")) return false;
        String sub = args.length > 1 ? args[1].toLowerCase() : "";
        String name = args.length > 2 ? clean(args[2]) : "";
        if (sub.equals("save") && !name.isEmpty()) {
            TeamVisuals.say(save(name) ? "Конфиг сохранён: " + name : "Не удалось сохранить " + name);
        } else if (sub.equals("load") && !name.isEmpty()) {
            TeamVisuals.say(load(name) ? "Конфиг загружен: " + name : "Конфиг не найден: " + name);
        } else if (sub.equals("delete") && !name.isEmpty()) {
            TeamVisuals.say(delete(name) ? "Конфиг удалён: " + name : "Конфиг не найден: " + name);
        } else if (sub.equals("list")) {
            TeamVisuals.say(names().isEmpty() ? "Конфигов пока нет" : "Конфиги: " + String.join(", ", names()));
        } else if (sub.equals("folder")) {
            TeamVisuals.say("Папка: " + dir().getAbsolutePath());
        } else {
            TeamVisuals.say(".cfg save|load|delete <имя>, .cfg list, .cfg folder");
        }
        return true;
    }
}
