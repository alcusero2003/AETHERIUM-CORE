package io.aetherium.protocol;
/** Initial packet identifiers; payload schemas will be versioned separately. */
public enum PacketType { HELLO, HANDSHAKE, PLAYER_SNAPSHOT, UI_ACTION, SYNC_RESPONSE }
