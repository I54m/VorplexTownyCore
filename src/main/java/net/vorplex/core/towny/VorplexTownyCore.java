package net.vorplex.core.towny;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.palmergames.bukkit.towny.TownyAPI;
import com.palmergames.bukkit.towny.object.Nation;
import com.palmergames.bukkit.towny.object.Town;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.vorplex.core.towny.chat.*;
import net.vorplex.core.towny.leaderboards.nations.NationBank;
import net.vorplex.core.towny.leaderboards.nations.NationResidents;
import net.vorplex.core.towny.leaderboards.objects.NationLeaderboardInfo;
import net.vorplex.core.towny.leaderboards.objects.TownLeaderboardInfo;
import net.vorplex.core.towny.leaderboards.towns.TownBank;
import net.vorplex.core.towny.leaderboards.towns.TownLandClaimed;
import net.vorplex.core.towny.leaderboards.towns.TownResidents;
import net.vorplex.core.towny.leaderboards.util.LeaderBoardSign;
import net.vorplex.core.towny.leaderboards.util.LeaderboardSignsCommand;
import net.vorplex.core.towny.plotvouchers.GiveCommand;
import net.vorplex.core.towny.plotvouchers.PlayerInteractListener;
import net.vorplex.core.towny.toomanytourneys.TMTCommands;
import net.vorplex.core.towny.toomanytourneys.TMTUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class VorplexTownyCore extends JavaPlugin {

    @Getter @Setter(AccessLevel.PRIVATE)
    private static VorplexTownyCore instance;
    public static ArrayList<LeaderBoardSign> leaderBoardSigns = new ArrayList<>();
    private final File leaderboardSignsFile = new File(getDataFolder(), "leaderboard_signs.json");

    @Override
    public void onEnable() {
        long startTime = System.nanoTime();
        getComponentLogger().info("");
        getComponentLogger().info(Component.text("██╗   ██╗ ██████╗ ██████╗ ██████╗ ██╗     ███████╗██╗  ██╗").color(NamedTextColor.LIGHT_PURPLE));
        getComponentLogger().info(Component.text("██║   ██║██╔═══██╗██╔══██╗██╔══██╗██║     ██╔════╝╚██╗██╔╝").color(NamedTextColor.LIGHT_PURPLE));
        getComponentLogger().info(Component.text("██║   ██║██║   ██║██████╔╝██████╔╝██║     █████╗   ╚███╔╝").color(NamedTextColor.LIGHT_PURPLE));
        getComponentLogger().info(Component.text("╚██╗ ██╔╝██║   ██║██╔══██╗██╔═══╝ ██║     ██╔══╝   ██╔██╗").color(NamedTextColor.LIGHT_PURPLE));
        getComponentLogger().info(Component.text(" ╚████╔╝ ╚██████╔╝██║  ██║██║     ███████╗███████╗██╔╝ ██╗").color(NamedTextColor.LIGHT_PURPLE));
        getComponentLogger().info(Component.text("  ╚═══╝   ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚══════╝╚══════╝╚═╝  ╚═╝").color(NamedTextColor.LIGHT_PURPLE));
        getComponentLogger().info(Component.text("       ___  __                    __   __   __   ___").color(NamedTextColor.DARK_PURPLE));
        getComponentLogger().info(Component.text("        |  /  \\ |  | |\\ | \\ /    /  ` /  \\ |__) |__ ").color(NamedTextColor.DARK_PURPLE));
        getComponentLogger().info(Component.text("        |  \\__/ |/\\| | \\|  |     \\__, \\__/ |  \\ |___").color(NamedTextColor.DARK_PURPLE));
        getComponentLogger().info("───────────────────────────────────────────────────────────");
        getComponentLogger().info(Component.text("Developed by I54m").color(NamedTextColor.RED));
        getComponentLogger().info(Component.text("v" + getPluginMeta().getVersion() + " Running on " + getServer().getVersion()).color(NamedTextColor.RED));
        getComponentLogger().info("───────────────────────────────────────────────────────────");

        setInstance(this);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            getComponentLogger().error("PlaceholderAPI has not been detected!");
            throw new IllegalStateException("PlaceholderAPI is required for this plugin to run!");
        } else getComponentLogger().info(Component.text("PlaceholderAPI Detected!").color(NamedTextColor.GREEN));
        if (Bukkit.getPluginManager().getPlugin("Towny") == null) {
            getComponentLogger().error("Towny has not been detected!");
            throw new IllegalStateException("Towny is required for this plugin to run!");
        } else getComponentLogger().info(Component.text("Towny Detected!").color(NamedTextColor.GREEN));
        if (Bukkit.getPluginManager().getPlugin("ChatShare") == null) {
            getComponentLogger().error("ChatShare has not been detected! Chat tags Disabled");
        } else {
            getComponentLogger().info(Component.text("ChatShare Detected!").color(NamedTextColor.GREEN));
            ChatShareHook.setup(Bukkit.getPluginManager().getPlugin("ChatShare"));
        }
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") == null) {
            getComponentLogger().error("ProtocolLib has not been detected! TooManyTourneys Disabled");
        } else {
            getComponentLogger().info(Component.text("ProtocolLib Detected!").color(NamedTextColor.GREEN));
            TMTUtils.setup();
        }

        LoadLeaderboardSigns();

        // Loads formats from config
        ChatUtils.loadFormats();

        getComponentLogger().info(Component.text("Registering Commands...").color(NamedTextColor.GREEN));
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register(GiveCommand.COMMAND_NODE);
            commands.registrar().register(LeaderboardSignsCommand.COMMAND_NODE);
            commands.registrar().register(TownChatCommand.COMMAND_NODE, List.of("tc", "chattown"));
            commands.registrar().register(NationChatCommand.COMMAND_NODE, List.of("nc", "chatnation"));
            commands.registrar().register(TownSpyCommand.COMMAND_NODE, List.of("spytc", "spytown"));
            commands.registrar().register(NationSpyCommand.COMMAND_NODE, List.of("spync", "spynation"));
            if (TMTUtils.isEnabled())
                commands.registrar().register(TMTCommands.COMMAND_NODE, List.of("tmt", "tourneytoggle"));
        });
        getComponentLogger().info(Component.text("Registered Commands!").color(NamedTextColor.GREEN));

        getComponentLogger().info(Component.text("Registering event listeners...").color(NamedTextColor.GREEN));
        getServer().getPluginManager().registerEvents(new PlayerInteractListener(), this);
        getServer().getPluginManager().registerEvents(new AsyncChatListener(), this);
        getComponentLogger().info(Component.text("Registered event listeners!").color(NamedTextColor.GREEN));
        getComponentLogger().info(Component.text("Registering leaderboard placeholders for PAPI...").color(NamedTextColor.GREEN));
        new PAPIPlaceholders(this).register();
        getComponentLogger().info(Component.text("Registered leaderboard placeholders for PAPI!").color(NamedTextColor.GREEN));
        //task to update scores and leaderboard signs
        this.getServer().getScheduler().runTaskTimer(this, () -> this.getServer().getScheduler().runTaskAsynchronously(this, () -> {
            this.updateScores();
            //wait until scores are updated before triggering sign update on main thread - this avoids race conditions
            this.getServer().getScheduler().runTask(this, this::updateSigns);
        }), 20, 200);
        //Task to remove offline players from the townchat and nationchat toggle lists
        this.getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            ChatUtils.townChat.removeIf(player -> !player.isOnline());
            ChatUtils.nationChat.removeIf(player -> !player.isOnline());
        }, 20, 200);
        getComponentLogger().info(Component.text("Plugin loaded in: " + (System.nanoTime() - startTime) / 1000000 + "ms!").color(NamedTextColor.GREEN));
        getComponentLogger().info("───────────────────────────────────────────────────────────");
    }

    @Override
    public void onDisable() {
        SaveLeaderboardSigns();
    }

    private void SaveLeaderboardSigns() {
        getComponentLogger().info(Component.text("Saving leaderboard sign data...").color(NamedTextColor.GREEN));
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileWriter writer = new FileWriter(leaderboardSignsFile, false)) {
            gson.toJson(leaderBoardSigns, writer);
            // ensure writer is flushed and closed correctly
            writer.flush();
            writer.close();
            getComponentLogger().info(Component.text("Saved leaderboard sign data!").color(NamedTextColor.GREEN));
        } catch (IOException e) {
            getComponentLogger().error("An error occurred while saving leaderboard sign data!");
            e.printStackTrace();
        }
    }

    private void LoadLeaderboardSigns() {
        if (leaderboardSignsFile.exists()) {
            getComponentLogger().info(Component.text("Leaderboard sign data found! Attempting to load...").color(NamedTextColor.GREEN));
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (FileReader reader = new FileReader(leaderboardSignsFile)) {
                Type listType = new TypeToken<ArrayList<LeaderBoardSign>>(){}.getType();
                ArrayList<LeaderBoardSign> json = gson.fromJson(reader, listType);
                if (json != null && !json.isEmpty()) {
                    leaderBoardSigns = json;
                    getComponentLogger().info(Component.text("Loaded leaderboard sign data!").color(NamedTextColor.GREEN));
                } else getComponentLogger().info(Component.text("File was empty - No data to load!").color(NamedTextColor.GREEN));
            } catch (Exception e) {
                getComponentLogger().error("An error occurred while loading leaderboard sign data!");
                e.printStackTrace();
            }
        } else{
            getComponentLogger().info(Component.text("No Leaderboard sign data was found, Creating files...").color(NamedTextColor.YELLOW));
            try {
                if (!getDataFolder().exists()) getDataFolder().mkdir();
                if (!leaderboardSignsFile.exists()) leaderboardSignsFile.createNewFile();
                getComponentLogger().info(Component.text("Created leaderboard sign data files!").color(NamedTextColor.GREEN));
            } catch (IOException e) {
                getComponentLogger().error("An error occurred while creating leaderboard sign data files!");
                e.printStackTrace();
            }
        }
    }

    public static @NotNull ItemStack getVoucherItem(int amount) {
        final Style TITLE_STYLE = Style.style(
                NamedTextColor.LIGHT_PURPLE,
                TextDecoration.BOLD
        ).decoration(TextDecoration.ITALIC, false);
        final Style TITLE_SECONDARY_STYLE = Style.style(
                        NamedTextColor.GRAY
                ).decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, false);
        final Style LORE_STYLE = Style.style(
                NamedTextColor.WHITE
        ).decoration(TextDecoration.ITALIC, false);

        ItemStack voucher = ItemStack.of(Material.PAPER, amount);
        voucher.setData(DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData().addFloat(200381.0f).build());
        ItemMeta vm = voucher.getItemMeta();
        vm.displayName(Component.text("Bonus Town Plot Voucher", TITLE_STYLE)
                .append(Component.text(" (Right Click)", TITLE_SECONDARY_STYLE)));
        ArrayList<Component> lore = new ArrayList<>();
        lore.add(Component.text("Redeem this to get extra town", LORE_STYLE));
        lore.add(Component.text("plots that your mayor can claim!", LORE_STYLE));
        vm.lore(lore);
        NamespacedKey voucherKey = new NamespacedKey(getInstance(), "plot_voucher");
        vm.setItemModel(new NamespacedKey("nexo", "pack1_scroll4"));
        voucher.setItemMeta(vm);
        voucher.editPersistentDataContainer(pdc -> pdc.set(voucherKey, PersistentDataType.BOOLEAN, true));
        return voucher;
    }

    public void updateSigns(){
        for (int i = 0; i< leaderBoardSigns.size(); i++){
            LeaderBoardSign leaderBoardSign = leaderBoardSigns.get(i);
            try {
                leaderBoardSign.updateSign();
            } catch (Exception e) {
                leaderBoardSigns.remove(leaderBoardSign);
                getComponentLogger().error("Error occurred while updating sign at: {}! Sign will no longer be updated!", leaderBoardSign.getLocation());
                e.printStackTrace();
            }
        }
    }

    private void clearScores(){
        TownBank.scores.clear();
        NationBank.scores.clear();
        NationResidents.scores.clear();
        TownResidents.scores.clear();
        TownLandClaimed.scores.clear();
    }

    public void updateScores() {
        clearScores();
        // richest towns
        try {
            List<Town> towns = TownyAPI.getInstance().getTowns().stream()
                    .filter((Town t) -> !t.getMayor().isNPC())
                    .sorted(Comparator.comparingDouble((Town t) -> t.getAccount().getHoldingBalance()).reversed())
                    .limit(10)
                    .toList();

            for (int i = 0; i < towns.size(); i++) {
                Town t = towns.get(i);
                try {
                    TownBank.scores.put(i + 1, new TownLeaderboardInfo(t,
                            t.getAccount().getHoldingFormattedBalance(),
                            t.getMayor().getName()
                    ));
                } catch (Exception e) {
                    throw new Exception("Unable to get Richest Town score for town: " + t.getName() + " (Town UUID: " + t.getUUID() + ")", e);
                }
            }

        } catch (Exception e) {
            getComponentLogger().error("Error unable to calculate scores for richest towns! Error message: {} \nError Cause Message: {}", e.getMessage(), e.getCause().getMessage());
        }

        //most residents towns
        try {
            List<Town> towns = TownyAPI.getInstance().getTowns().stream()
                    .filter((Town t) -> !t.getMayor().isNPC())
                    .sorted(Comparator.comparingInt(Town::getNumResidents).reversed())
                    .limit(10)
                    .toList();

            for (int i = 0; i < towns.size(); i++) {
                Town t = towns.get(i);
                try {
                    TownResidents.scores.put(i + 1, new TownLeaderboardInfo(t,
                            String.valueOf(t.getNumResidents()),
                            t.getMayor().getName()
                    ));
                } catch (Exception e) {
                    throw new Exception("Unable to get Town Residents score for town: " + t.getName() + " (Town UUID: " + t.getUUID() + ")", e);
                }
            }
        } catch (Exception e) {
            getComponentLogger().error("Error unable to calculate scores for town's residents! Error message: {} \nError Cause Message: {}", e.getMessage(), e.getCause().getMessage());
        }

        //most claims towns
        try {
            List<Town> towns = TownyAPI.getInstance().getTowns().stream()
                    .filter((Town t) -> !t.getMayor().isNPC())
                    .sorted(Comparator.comparingInt(Town::getNumTownBlocks).reversed())
                    .limit(10)
                    .toList();

            for (int i = 0; i < towns.size(); i++) {
                Town t = towns.get(i);
                try {
                    TownLandClaimed.scores.put(i + 1, new TownLeaderboardInfo(t,
                            String.valueOf(t.getNumTownBlocks()),
                            t.getMayor().getName()
                    ));
                } catch (Exception e) {
                    throw new Exception("Unable to get Town Claims score for town: " + t.getName() + " (Town UUID: " + t.getUUID() + ")", e);
                }
            }
        } catch (Exception e) {
            getComponentLogger().error("Error unable to calculate scores for town's land claimed! Error message: {} \nError Cause Message: {}", e.getMessage(), e.getCause().getMessage());
        }

        //richest nations
        try {
            List<Nation> nations = TownyAPI.getInstance().getNations().stream()
                    .filter((Nation n) -> !n.getKing().isNPC())
                    .sorted(Comparator.comparingDouble((Nation n) -> n.getAccount().getHoldingBalance()).reversed())
                    .limit(10)
                    .toList();

            for (int i = 0; i < nations.size(); i++) {
                Nation n = nations.get(i);
                try {
                    NationBank.scores.put(i + 1, new NationLeaderboardInfo(n,
                            n.getAccount().getHoldingFormattedBalance(),
                            n.getKing().getName()
                    ));
                } catch (Exception e) {
                    throw new Exception("Unable to get Richest Nation score for nation: " + n.getName() + " (Nation UUID: " + n.getUUID() + ")", e);
                }
            }
        } catch (Exception e) {
            getComponentLogger().error("Error unable to calculate scores for richest nations! Error message: {} \nError Cause Message: {}", e.getMessage(), e.getCause().getMessage());
        }

        //most residents nations
        try {
            List<Nation> nations = TownyAPI.getInstance().getNations().stream()
                    .filter((Nation n) -> !n.getKing().isNPC())
                    .sorted(Comparator.comparingInt(Nation::getNumResidents).reversed())
                    .limit(10)
                    .toList();

            for (int i = 0; i < nations.size(); i++) {
                Nation n = nations.get(i);
                try {
                    NationResidents.scores.put(i + 1, new NationLeaderboardInfo(n,
                            String.valueOf(n.getNumResidents()),
                            n.getKing().getName()
                    ));
                } catch (Exception e) {
                    throw new Exception("Unable to get Nation Residents score for nation: " + n.getName() + " (Nation UUID: " + n.getUUID() + ")", e);
                }
            }
        } catch (Exception e) {
            getComponentLogger().error("Error unable to calculate scores for nation's residents! Error message: {} \nError Cause Message: {}", e.getMessage(), e.getCause().getMessage());
        }
    }
}
