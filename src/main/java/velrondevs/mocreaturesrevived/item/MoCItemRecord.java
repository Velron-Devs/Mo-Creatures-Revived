package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCItemRecord extends MoCItem {

    /** Canción de tocadiscos (se genera por datagen). */
    public static final ResourceKey<JukeboxSong> SHUFFLING =
            ResourceKey.create(Registries.JUKEBOX_SONG, MoCreaturesRevived.id("shuffling"));

    public MoCItemRecord(Item.Properties properties) {
        super(properties.jukeboxPlayable(SHUFFLING));
    }
}
