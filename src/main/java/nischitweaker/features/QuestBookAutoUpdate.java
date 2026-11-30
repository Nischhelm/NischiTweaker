package nischitweaker.features;

import betterquesting.api.properties.NativeProps;
import betterquesting.api.storage.BQ_Settings;
import betterquesting.api.utils.JsonHelper;
import betterquesting.api.utils.NBTConverter;
import betterquesting.handlers.SaveLoadHandler;
import betterquesting.questing.QuestDatabase;
import betterquesting.questing.QuestLineDatabase;
import betterquesting.storage.QuestSettings;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import nischitweaker.Tags;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class QuestBookAutoUpdate {
    private static final String HASH_FILE = "nischitweaker_defaultquests.sha1";

    /** Same reload as BQ's update button and /bq_admin default load, run once per change of DefaultQuests.json */
    public static void update() {
        File defaults = new File(BQ_Settings.defaultDir, "DefaultQuests.json");
        if(BQ_Settings.curWorldDir == null || !defaults.exists()) return;
        File hashFile = new File(BQ_Settings.curWorldDir, HASH_FILE);
        try {
            String hash = sha1(Files.readAllBytes(defaults.toPath()));
            if(hashFile.exists() && hash.equals(new String(Files.readAllBytes(hashFile.toPath()), StandardCharsets.UTF_8).trim())) return;

            if(QuestSettings.INSTANCE.getProperty(NativeProps.EDIT_MODE)) {
                Tags.LOGGER.info("Quest book not updated from DefaultQuests.json, world is in edit mode");
                return;
            }
            NBTTagCompound json = NBTConverter.JSONtoNBT_Object(JsonHelper.ReadFromFile(defaults), new NBTTagCompound(), true);
            QuestSettings newSettings = new QuestSettings();
            newSettings.readFromNBT(json.getCompoundTag("questSettings"));
            String packName = newSettings.getProperty(NativeProps.PACK_NAME);
            if(!packName.equals(QuestSettings.INSTANCE.getProperty(NativeProps.PACK_NAME))) {
                Tags.LOGGER.info("Quest book not updated from DefaultQuests.json, world uses quest pack {} instead of {}", QuestSettings.INSTANCE.getProperty(NativeProps.PACK_NAME), packName);
                return;
            }

            boolean hardcore = QuestSettings.INSTANCE.getProperty(NativeProps.HARDCORE);
            NBTTagList progress = QuestDatabase.INSTANCE.writeProgressToNBT(new NBTTagList(), null);
            QuestSettings.INSTANCE.readFromNBT(json.getCompoundTag("questSettings"));
            QuestDatabase.INSTANCE.readFromNBT(json.getTagList("questDatabase", 10), false);
            QuestLineDatabase.INSTANCE.readFromNBT(json.getTagList("questLines", 10), false);
            QuestDatabase.INSTANCE.readProgressFromNBT(progress, false);
            QuestSettings.INSTANCE.setProperty(NativeProps.EDIT_MODE, false);
            QuestSettings.INSTANCE.setProperty(NativeProps.HARDCORE, hardcore);
            SaveLoadHandler.INSTANCE.resetUpdate();
            SaveLoadHandler.INSTANCE.markDirty();
            SaveLoadHandler.INSTANCE.saveDatabases();

            Files.write(hashFile.toPath(), hash.getBytes(StandardCharsets.UTF_8));
            Tags.LOGGER.info("Updated quest book from DefaultQuests.json");
        } catch(IOException | NoSuchAlgorithmException e) {
            Tags.LOGGER.error("Failed to update quest book from DefaultQuests.json", e);
        }
    }

    private static String sha1(byte[] data) throws NoSuchAlgorithmException {
        StringBuilder sb = new StringBuilder();
        for(byte b : MessageDigest.getInstance("SHA-1").digest(data)) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
