package com.ghostmod.autochipped.neoforge.capabilities;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class AutoWorkbenchEnergyStorage implements IEnergyStorage {

    private final AutoWorkbenchBlockEntity workbench;
    public static final int MAX_RECEIVE = 1000;

    public AutoWorkbenchEnergyStorage(AutoWorkbenchBlockEntity workbench) {
        this.workbench = workbench;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        if (!canReceive() || toReceive <= 0) {
            return 0;
        }

        int capacityLeft = workbench.getCapacity() - workbench.getStoredPower();
        int energyReceived = Mth.clamp(capacityLeft, 0, Math.min(MAX_RECEIVE, toReceive));
        if (!simulate)
            workbench.setPower(workbench.getStoredPower() + energyReceived);
        return energyReceived;
    }

    @Override
    public int extractEnergy(int i, boolean bl) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return workbench.getStoredPower();
    }

    @Override
    public int getMaxEnergyStored() {
        return workbench.getCapacity();
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
