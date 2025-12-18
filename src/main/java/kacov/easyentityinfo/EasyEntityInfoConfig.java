package kacov.easyentityinfo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class EasyEntityInfoConfig {

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final File FILE =
            FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("easyentityinfo.json")
                    .toFile();

    public boolean enabled = true;
    public boolean showItems = true;
    public boolean showPlayerModel = true;
    public boolean showHealth = true;
    public boolean showNameTag = true;

    public int guiX = -1;
    public int guiY = -1;

    public static EasyEntityInfoConfig INSTANCE;

    public static void load() {
        try {
            if (FILE.exists()) {
                INSTANCE = GSON.fromJson(new FileReader(FILE), EasyEntityInfoConfig.class);
            } else {
                INSTANCE = new EasyEntityInfoConfig();
                save();
            }
        } catch (Exception e) {
            INSTANCE = new EasyEntityInfoConfig();
            e.printStackTrace();
        }
    }

    public static void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(INSTANCE, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
