package com.groid.cinematics.added.lab.iron;
/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public interface IMagicEntity {
    default boolean isCasting() { return false; }
    default MagicData getMagicData() { return MagicData.NONE; }
}
