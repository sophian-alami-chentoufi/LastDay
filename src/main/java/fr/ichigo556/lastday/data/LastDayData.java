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
    public boolean trial3Solved = false; // évite que la réparation périodique ne restaure les 2 blocs cassés par l'épreuve 3

    //AncientObservatory ruins
    public boolean ruinedObservatoryGenerated = false;

    //Localisator on/off
    public BlockPos activatedLocalisator = null;
    public long localisatorDeactivateTick = -1;


    //gestion d'une boucle
    public int time = 0;
    public boolean lastDayEnded = false; //si la dimension est arrivé a son terme
    public boolean finalMusicPlayed = false; // si reseting a été joué
    public int boucle = 0; //Le numéro de la boucle


    //gestion de la structure Eternal Place
    public BlockPos eternalPlacePos;
    public boolean eternalPlaceGenerated = false;

    public boolean twoMinutesWarningPlayed = false;

    public boolean bossActive = false;      // le boss est actuellement présent/en combat
    public boolean trial5Failed = false;    // l'invocation a échoué ce cycle (retry possible sans incrémenter boucle)
    public boolean trial5Won = false;       // le combat a été gagné : plus jamais réinitialisable

    public boolean endSkipOffered = false; // le choix "sauter la fin des temps" est en attente
    public boolean finalStarGiven = false; // l'étoile finale a été donnée (une seule fois)



    // Joueurs actuellement dans la zone d'épreuve de eternal_place_1
    public Set<UUID> playersInTrial1 = new HashSet<>();
    // Joueurs actuellement dans la zone d'épreuve de eternal_place_2
    public Set<UUID> playersInTrial2 = new HashSet<>();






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

        localisatorDeactivateTick = nbt.getLong("localisatorDeactivateTick");

        boucle = nbt.getInteger("boucle");
        time = nbt.getInteger("time");
        lastDayEnded = nbt.getBoolean("lastDayEnded");
        finalMusicPlayed = nbt.getBoolean("finalMusicPlayed");

        if (nbt.hasKey("localisatorX")) {
            activatedLocalisator = new BlockPos(
                    nbt.getInteger("localisatorX"),
                    nbt.getInteger("localisatorY"),
                    nbt.getInteger("localisatorZ")
            );
        }

        if(nbt.hasKey("observatoryX")){
            observatoryPos = new BlockPos(
                    nbt.getInteger("observatoryX"),
                    nbt.getInteger("observatoryY"),
                    nbt.getInteger("observatoryZ"));
        }

        if (nbt.hasKey("EternalPlacePos")) {
            eternalPlacePos = BlockPos.fromLong(
                    nbt.getLong("EternalPlacePos")
            );
        }

        eternalPlaceGenerated = nbt.getBoolean("EternalPlaceGenerated");




        playersInTrial1.clear();
        NBTTagList list2 = nbt.getTagList("playersInTrial1", 8);
        for(int i = 0; i < list2.tagCount(); i++){
            String id = list2.getStringTagAt(i);
            playersInTrial1.add(UUID.fromString(id));
        }
        playersInTrial2.clear();
        NBTTagList list3 = nbt.getTagList("playersInTrial2", 8);
        for(int i = 0; i < list3.tagCount(); i++){
            String id = list3.getStringTagAt(i);
            playersInTrial2.add(UUID.fromString(id));
        }

        trial3Solved = nbt.getBoolean("Trial3Solved");

        twoMinutesWarningPlayed = nbt.getBoolean("twoMinutesWarningPlayed");

        bossActive = nbt.getBoolean("bossActive");
        trial5Failed = nbt.getBoolean("trial5Failed");
        trial5Won = nbt.getBoolean("trial5Won");

        endSkipOffered = nbt.getBoolean("endSkipOffered");
        finalStarGiven = nbt.getBoolean("finalStarGiven");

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

        compound.setLong("localisatorDeactivateTick", localisatorDeactivateTick);

        compound.setInteger("boucle", boucle);
        compound.setInteger("time", time);
        compound.setBoolean("lastDayEnded", lastDayEnded);
        compound.setBoolean("finalMusicPlayed", finalMusicPlayed);

        if (activatedLocalisator != null) {
            compound.setInteger("localisatorX", activatedLocalisator.getX());
            compound.setInteger("localisatorY", activatedLocalisator.getY());
            compound.setInteger("localisatorZ", activatedLocalisator.getZ());
        }



        if(observatoryPos != null){
            compound.setInteger("observatoryX", observatoryPos.getX());
            compound.setInteger("observatoryY", observatoryPos.getY());
            compound.setInteger("observatoryZ", observatoryPos.getZ());
        }

        if (eternalPlacePos != null) {
            compound.setLong("EternalPlacePos", eternalPlacePos.toLong());
        }

        compound.setBoolean("EternalPlaceGenerated", eternalPlaceGenerated);





        NBTTagList list2 = new NBTTagList();
        for(UUID uuid : playersInTrial1){
            list2.appendTag(new NBTTagString(uuid.toString()));
        }
        compound.setTag("playersInTrial1", list2);
        NBTTagList list3 = new NBTTagList();
        for(UUID uuid : playersInTrial2){
            list3.appendTag(new NBTTagString(uuid.toString()));
        }
        compound.setTag("playersInTrial2", list3);



        compound.setBoolean("Trial3Solved", trial3Solved);

        compound.setBoolean("twoMinutesWarningPlayed", twoMinutesWarningPlayed);

        compound.setBoolean("bossActive", bossActive);
        compound.setBoolean("trial5Failed", trial5Failed);
        compound.setBoolean("trial5Won", trial5Won);

        compound.setBoolean("endSkipOffered", endSkipOffered);
        compound.setBoolean("finalStarGiven", finalStarGiven);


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