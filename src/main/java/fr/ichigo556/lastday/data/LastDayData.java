package fr.ichigo556.lastday.data;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class LastDayData extends WorldSavedData {

    private static final String DATA_NAME = "lastday_data";

    //Stones
    public Set<UUID> candidatStopStone = new HashSet<>();

    //AncientObservatory
    public BlockPos observatoryPos = null;
    public boolean observatoryGenerated = false;

    public boolean ruinedObservatoryGenerated = false;




    // Constructeurs obligatoires
    public LastDayData() {
        super(DATA_NAME);
    }

    public LastDayData(String name) {
        super(name);
    }








    // 🔹 Chargement (lecture)
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        candidatStopStone.clear();

        NBTTagList list = nbt.getTagList("joueurs", 8);

        for(int i = 0; i < list.tagCount(); i++){
            String id = list.getStringTagAt(i);
            candidatStopStone.add(UUID.fromString(id));
        }

        observatoryGenerated = nbt.getBoolean("observatoryGenerated");
        ruinedObservatoryGenerated = nbt.getBoolean("ruinedObservatoryGenerated");

        if(nbt.hasKey("observatoryX")){
            observatoryPos = new BlockPos(
                    nbt.getInteger("observatoryX"),
                    nbt.getInteger("observatoryY"),
                    nbt.getInteger("observatoryZ"));
        }

    }







    // 🔹 Sauvegarde (écriture)
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagList list = new NBTTagList();

        for(UUID uuid : candidatStopStone){
            list.appendTag(new NBTTagString(uuid.toString()));
        }

        compound.setTag("joueurs", list);

        compound.setBoolean("observatoryGenerated", observatoryGenerated);
        compound.setBoolean("ruinedObservatoryGenerated", ruinedObservatoryGenerated);

        if(observatoryPos != null){
            compound.setInteger("observatoryX", observatoryPos.getX());
            compound.setInteger("observatoryY", observatoryPos.getY());
            compound.setInteger("observatoryZ", observatoryPos.getZ());
        }

        return compound;

    }






    // 🔹 Getter (singleton par monde)
    public static LastDayData get(World world) {
        LastDayData data = (LastDayData) world.getPerWorldStorage().getOrLoadData(LastDayData.class, DATA_NAME);

        if (data == null) {
            data = new LastDayData();
            world.getPerWorldStorage().setData(DATA_NAME, data);
        }

        return data;
    }
}