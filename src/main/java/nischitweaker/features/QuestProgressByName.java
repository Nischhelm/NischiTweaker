package nischitweaker.features;

import betterquesting.api.properties.NativeProps;
import betterquesting.api.questing.IQuest;
import betterquesting.api2.storage.DBEntry;
import betterquesting.questing.QuestDatabase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import nischitweaker.Tags;

import java.util.*;

public class QuestProgressByName {
    private static final String NAME_TAG = "nischitweaker:name";
    private static final String ID_TAG = "questID";

    public static void addNames(QuestDatabase db, NBTTagList progress) {
        for(int i = 0; i < progress.tagCount(); i++) {
            NBTTagCompound tag = progress.getCompoundTagAt(i);
            IQuest quest = db.getValue(tag.getInteger(ID_TAG));
            if(quest != null) tag.setString(NAME_TAG, quest.getProperty(NativeProps.NAME));
        }
    }

    /** Moves each progress entry to the quest with the same name; entries without a usable name keep their quest ID */
    public static NBTTagList remap(QuestDatabase db, NBTTagList progress) {
        Map<String, Integer> idsByName = new HashMap<>();
        Set<String> ambiguous = new HashSet<>();
        for(DBEntry<IQuest> entry : db.getEntries()) {
            String name = entry.getValue().getProperty(NativeProps.NAME);
            if(idsByName.put(name, entry.getID()) != null) ambiguous.add(name);
        }
        for(String name : ambiguous) Tags.LOGGER.warn("Quest name {} is used by multiple quests, their progress is matched by quest ID", name);

        Map<String, Integer> nameCounts = new HashMap<>();
        for(int i = 0; i < progress.tagCount(); i++) {
            NBTTagCompound tag = progress.getCompoundTagAt(i);
            if(tag.hasKey(NAME_TAG)) nameCounts.merge(tag.getString(NAME_TAG), 1, Integer::sum);
        }
        nameCounts.forEach((name, count) -> { if(count > 1) ambiguous.add(name); });

        NBTTagList result = new NBTTagList();
        Set<Integer> claimed = new HashSet<>();
        List<NBTTagCompound> byId = new ArrayList<>();
        int moved = 0;
        for(int i = 0; i < progress.tagCount(); i++) {
            NBTTagCompound tag = progress.getCompoundTagAt(i);
            String name = tag.getString(NAME_TAG);
            if(!tag.hasKey(NAME_TAG) || ambiguous.contains(name)) {
                byId.add(tag);
                continue;
            }
            Integer id = idsByName.get(name);
            if(id == null) {
                if(!tag.getTagList("completed", 10).isEmpty()) Tags.LOGGER.warn("Dropped progress of removed quest {} ({})", tag.getInteger(ID_TAG), name);
                continue;
            }
            if(id != tag.getInteger(ID_TAG)) {
                tag = tag.copy();
                tag.setInteger(ID_TAG, id);
                moved++;
            }
            claimed.add(id);
            result.appendTag(tag);
        }
        for(NBTTagCompound tag : byId) {
            int id = tag.getInteger(ID_TAG);
            if(claimed.contains(id)) Tags.LOGGER.warn("Dropped progress of quest {} ({}), its ID now belongs to another quest", id, tag.getString(NAME_TAG));
            else result.appendTag(tag);
        }
        if(moved > 0) Tags.LOGGER.info("Moved progress of {} quests to their new quest IDs", moved);
        return result;
    }
}
