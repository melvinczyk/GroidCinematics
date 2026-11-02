package com.groid.cinematics.added.archaion.api.entity;


import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.misc.DynamicWeightedList;
import java.util.List;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public class ActionManager<T extends Entity> {
    private final T entity;
    private final DynamicWeightedList.Builder<ManagedAction<T>> actionBuilder = DynamicWeightedList.builder();
    @Nullable
    private DynamicWeightedList<ManagedAction<T>> action;
    private boolean dirty = true;
    @Nullable
    private ManagedAction<T> currentAction;
    @Nullable
    private ManagedAction<T> priorityAction;

    public ActionManager(T entity) {
        this.entity = entity;
    }

    public void setPriorityAction(ManagedAction<T> action) {
        this.priorityAction = action;
    }

    public final void addAction(ManagedAction<T> task, int weight) {
        if (weight <= 0) {
            throw new IllegalStateException("Weight of a ManagedAction cannot be 0 or below.");
        }
        this.actionBuilder.add(task, weight);
        this.dirty = true;
    }

    public final void addAction(ManagedAction<T> task, ToIntFunction<ManagedAction<T>> weight) {
        this.actionBuilder.add(task, weight);
        this.dirty = true;
    }

    public void tick() {
        if (!this.entity.isAlive()) {
            this.stopCurrentAction();
            return;
        }
        if (this.priorityAction != null && this.priorityAction.canStart()) {
            if (this.currentAction != this.priorityAction) {
                this.stopCurrentAction();
                this.startAction(this.priorityAction);
            }
            if (!this.priorityAction.onTick()) {
                this.stopCurrentAction();
            }
            return;
        }
        if (this.currentAction != null) {
            if (!this.currentAction.onTick()) {
                this.stopCurrentAction();
                this.tryStartNewTask();
            }
        } else {
            this.tryStartNewTask();
        }
    }

    private DynamicWeightedList<ManagedAction<T>> getActions() {
        if (this.action == null || this.dirty) {
            this.action = this.actionBuilder.build();
            this.dirty = false;
        }
        return this.action;
    }

    private void tryStartNewTask() {
        List<DynamicWeightedList.Entry<ManagedAction<T>>> availableActions = this.getActions().unwrap().stream().filter(weighted -> weighted.value().canStart()).toList();
        if (availableActions.isEmpty()) {
            return;
        }
        RandomSource random = this.entity.level().getRandom();
        DynamicWeightedList.Builder<ManagedAction<T>> builder = DynamicWeightedList.builder();
        for (DynamicWeightedList.Entry<ManagedAction<T>> weighted2 : availableActions) {
            builder.add(weighted2.value(), weighted2.weight().applyAsInt(weighted2.value()));
        }
        builder.build().getRandom(random).ifPresent(this::startAction);
    }

    private void startAction(ManagedAction<T> action) {
        this.currentAction = action;
        this.currentAction.onStart();
    }

    public boolean isBusy() {
        return this.currentAction != null;
    }

    @Nullable
    public ManagedAction<T> getCurrentAction() {
        return this.currentAction;
    }

    public void stopCurrentAction() {
        if (this.currentAction != null) {
            this.currentAction.onStop();
            this.currentAction = null;
        }
    }
}

