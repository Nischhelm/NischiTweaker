package nischitweaker.config;

import meldexun.betterconfig.api.ConfigMigrationHelper;
import meldexun.betterconfig.api.tree.IConfigCategory;
import meldexun.betterconfig.api.tree.IConfigContext;
import meldexun.betterconfig.api.tree.IConfigElement;
import meldexun.betterconfig.api.tree.IConfigValue;
import nischitweaker.Tags;
import nischitweaker.config.folders.EBWizardryConfig;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

public class ConfigMigrator {
	private static boolean versionBelow(ArtifactVersion fileVersion, String version) {
		return fileVersion == null || fileVersion.compareTo(new DefaultArtifactVersion(version)) < 0;
	}

	public static <T extends IConfigContext<T>> void handleMigration(IConfigCategory<T> general, T context, ArtifactVersion fileVersion) {
		if(general.getElements().isEmpty() && general.getSubCategories().isEmpty()) return;
		if(versionBelow(fileVersion, "1.1")) migrateTo1_1(general); // cfg version 1.0 was used up to mod version 1.1.2.2
		if(versionBelow(fileVersion, "1.2")) migrateTo1_2(general); // cfg version 1.1 was used up to mod version 1.2.1
		if(versionBelow(fileVersion, "1.3")) migrateTo1_3(general, context); // cfg version 1.2 was used up to mod version 1.3.0.1
	}

	private static <T extends IConfigContext<T>> void migrateTo1_1(IConfigCategory<T> general) {
		try {
			IConfigCategory<T> enchanterTools = general.getSubCategories().get("Enchanter Tools");
			if(enchanterTools != null)
				ConfigMigrationHelper.renameElement(enchanterTools, "Fix Min Enchanting Lvl (Mixin & ASM Toggle", "Fix Min Enchanting Lvl (Mixin & ASM Toggle)");

			IConfigCategory<T> locks = general.getSubCategories().get("Locks");
			if(locks != null)
				ConfigMigrationHelper.renameCategory(locks, "Additional Lock Picks(MixinToggle)", "Lock Pick Strengths (MixinToggle)");
		} catch (Exception e) {
			Tags.LOGGER.error("Config migration to 1.1 failed", e);
			throw new RuntimeException("Config migration to 1.1 failed", e);
		}
	}

	// all config toggles that add mixins are named (MixinToggle)
	private static <T extends IConfigContext<T>> void migrateTo1_2(IConfigCategory<T> general) {
		try {
			IConfigCategory<T> bloodmoon = general.getSubCategories().get("Bloodmoon");
			if(bloodmoon != null) {
				renameIfPresent(bloodmoon, "Bloodmoon Minimum Phase (Mixin Toggle)", "Bloodmoon Minimum Phase (MixinToggle)");
				renameIfPresent(bloodmoon, "Lost Cities Bloodmoon Parasites (Mixin Toggle)", "Lost Cities Bloodmoon Parasites (MixinToggle)");
			}

			IConfigCategory<T> champions = general.getSubCategories().get("Champions");
			if(champions != null) {
				renameIfPresent(champions, "Damage Cap per growthFactor (Mixin Toggle)", "Damage Cap per growthFactor (MixinToggle)");
				renameIfPresent(champions, "Champion Parasite Chance Increase (Mixin Toggle)", "Champion Parasite Chance Increase (MixinToggle)");
			}

			IConfigCategory<T> electroblobsWizardry = general.getSubCategories().get("Electroblob's Wizardry");
			if(electroblobsWizardry != null)
				renameIfPresent(electroblobsWizardry, "Wizardry Unbreakable Blocks (Mixin Toggle)", "Wizardry Unbreakable Blocks (MixinToggle)");

			IConfigCategory<T> familiarFauna = general.getSubCategories().get("Familiar Fauna");
			if(familiarFauna != null)
				renameIfPresent(familiarFauna, "Pixie Max Spawn Height (Mixin Toggle)", "Pixie Max Spawn Height (MixinToggle)");

			IConfigCategory<T> theLostCities = general.getSubCategories().get("The Lost Cities");
			if(theLostCities != null)
				renameIfPresent(theLostCities, "Portal Phase Lock (Mixin Toggle)", "Portal Phase Lock (MixinToggle)");

			IConfigCategory<T> levelUpReloaded = general.getSubCategories().get("Level Up! Reloaded");
			if(levelUpReloaded != null)
				renameIfPresent(levelUpReloaded, "Fix Stealth (LevelUp2)", "Fix Stealth (MixinToggle)");

			IConfigCategory<T> locks = general.getSubCategories().get("Locks");
			if(locks != null)
				renameIfPresent(locks, "Lock Picking Pitch Multiplier", "Lock Picking Pitch Multiplier (MixinToggle)");

			IConfigCategory<T> modContainers = general.getSubCategories().get("Mod Containers");
			if(modContainers != null)
				renameIfPresent(modContainers, "Removed declared Dependencies", "Removed declared Dependencies (MixinToggle)");

			IConfigCategory<T> netherAPI = general.getSubCategories().get("Nether API");
			if(netherAPI != null)
				renameIfPresent(netherAPI, "Nether Biome Size", "Nether Biome Size (MixinToggle)");

			IConfigCategory<T> variedCommodities = general.getSubCategories().get("Varied Commodities");
			if(variedCommodities != null)
				renameIfPresent(variedCommodities, "Musket Loading Time", "Musket Loading Time (MixinToggle)");

			IConfigCategory<T> minecraft = general.getSubCategories().get("Minecraft");
			if(minecraft != null) {
				renameIfPresent(minecraft, "Frost Walker Size Multiplier", "Frost Walker Size Multiplier (MixinToggle)");
				renameIfPresent(minecraft, "New World Difficulty", "New World Difficulty (MixinToggle)");
				renameIfPresent(minecraft, "Boat Fall Breaking", "Boat Fall Breaking (MixinToggle)");
			}
			IConfigCategory<T> reskillable = general.getSubCategories().get("Reskillable");
			if(reskillable != null)
				renameIfPresent(reskillable, "Golden Osmosis Repairable Items", "Golden Osmosis Repairable Items (MixinToggle)");
		} catch (Exception e) {
			Tags.LOGGER.error("Config migration to 1.2 failed", e);
			throw new RuntimeException("Config migration to 1.2 failed", e);
		}
	}

	// wizardry toggles were regrouped by feature, a new toggle is off if any of the toggles it replaces was off
	private static <T extends IConfigContext<T>> void migrateTo1_3(IConfigCategory<T> general, T context) {
		try {
			IConfigCategory<T> wizardry = general.getSubCategories().get(EBWizardryConfig.NAME);
			if(wizardry != null) {
				String trades = "Modify Wizard Trades (MixinToggle)";
				String workbenchJei = "Disable Scroll & Armor Upgrade JEI Recipes (MixinToggle)";
				String drops = "Disable Wizard Gear Drops (MixinToggle)";
				mergeToggles(wizardry, context, EBWizardryConfig.DISABLE_ARMOR, trades, drops, "JEI Imbuement Recipes (MixinToggle)", "Disable Armor Charging (MixinToggle)");
				mergeToggles(wizardry, context, EBWizardryConfig.DISABLE_TOME_TRADES, trades);
				mergeToggles(wizardry, context, EBWizardryConfig.DISABLE_UPGRADE_TRADES, trades);
				mergeToggles(wizardry, context, EBWizardryConfig.DISABLE_WAND_DROPS, drops);
				mergeToggles(wizardry, context, EBWizardryConfig.DISABLE_ARMOR_UPGRADES, workbenchJei);
				mergeToggles(wizardry, context, EBWizardryConfig.DISABLE_SCROLLS, workbenchJei);
			}
		} catch (Exception e) {
			Tags.LOGGER.error("Config migration to 1.3 failed", e);
			throw new RuntimeException("Config migration to 1.3 failed", e);
		}
	}

	private static <T extends IConfigContext<T>> void mergeToggles(IConfigCategory<T> category, T context, String newName, String... oldNames) {
		boolean anyPresent = false;
		boolean allOn = true;
		for(String oldName : oldNames) {
			IConfigElement<T> element = category.getElements().get(oldName);
			if(!(element instanceof IConfigValue)) continue;
			anyPresent = true;
			if("false".equalsIgnoreCase(((IConfigValue<T>) element).getValue().trim())) allOn = false;
		}
		if(!anyPresent || category.getElements().containsKey(newName)) return;
		IConfigValue<T> value = context.createValue();
		value.setValue(String.valueOf(allOn));
		category.getElements().put(newName, value);
	}

	// ConfigMigrationHelper throws if the old name isn't in the file
	private static <T extends IConfigContext<T>> void renameIfPresent(IConfigCategory<T> category, String oldName, String newName) {
		if(category.getElements().containsKey(oldName)) ConfigMigrationHelper.renameElement(category, oldName, newName);
		else if(category.getSubCategories().containsKey(oldName)) ConfigMigrationHelper.renameCategory(category, oldName, newName);
	}
}
