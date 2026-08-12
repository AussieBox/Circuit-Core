package org.aussiebox.circuit_core.util;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;

public interface ExclusiveItemHolder {
    /// Allows an exclusive item for use.<br>
    /// Does not save, and the state will be lost upon the PlayerEntity being rebuilt.
    void circuitCore$allowItem(Item item);
    /// Disallows an exclusive item for use.<br>
    /// Does not save, and the state will be lost upon the PlayerEntity being rebuilt.
    void circuitCore$disallowItem(Item item);
    /// Returns whether an exclusive item is currently allowed for use.
    boolean circuitCore$itemAllowed(Item item);
    /// Allows an exclusive item for use.<br>
    /// Does not save, and the state will be lost upon the PlayerEntity being rebuilt.
    void circuitCore$allowItem(RegistryKey<Item> item);
    /// Disallows an exclusive item for use.<br>
    /// Does not save, and the state will be lost upon the PlayerEntity being rebuilt.
    void circuitCore$disallowItem(RegistryKey<Item> item);
    /// Returns whether an exclusive item is currently allowed for use.
    boolean circuitCore$itemAllowed(RegistryKey<Item> item);
    /// Syncs exclusive item data to the player's client.<br>
    /// Should never be called manually, as all other relevant methods should call this.
    void circuitCore$syncToClient();
}
