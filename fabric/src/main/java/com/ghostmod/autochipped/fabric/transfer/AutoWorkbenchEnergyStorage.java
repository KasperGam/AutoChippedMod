package com.ghostmod.autochipped.fabric.transfer;

import com.ghostmod.autochipped.common.entity.AutoWorkbenchBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import team.reborn.energy.api.EnergyStorage;

public class AutoWorkbenchEnergyStorage extends SnapshotParticipant<Integer> implements EnergyStorage {

    AutoWorkbenchBlockEntity workbench;
    public static final int MAX_RECEIVE = 100;

    public AutoWorkbenchEnergyStorage(AutoWorkbenchBlockEntity workbench) {
        this.workbench = workbench;
    }

    @Override
    protected Integer createSnapshot() {
        return workbench.getStoredPower();
    }

    @Override
    protected void readSnapshot(Integer snapshot) {
        workbench.setPower(snapshot);
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
        long inserted = Math.min(MAX_RECEIVE, Math.min(maxAmount, workbench.getCapacity() - workbench.getStoredPower()));

        if (inserted > 0) {
            updateSnapshots(transaction);
            workbench.setPower((int) (workbench.getStoredPower() + inserted));
            return inserted;
        }

        return 0;
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public long getAmount() {
        return workbench.getStoredPower();
    }

    @Override
    public long getCapacity() {
        return workbench.getCapacity();
    }

    @Override
    public boolean supportsExtraction() {
        return false;
    }

    @Override
    protected void onFinalCommit() {
        super.onFinalCommit();
        workbench.setChanged();
    }
}
