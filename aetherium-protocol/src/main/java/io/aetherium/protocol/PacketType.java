package io.aetherium.protocol;

/** Stable wire identifiers; never use enum ordinal values on the network. */
public enum PacketType {
    HELLO(1),
    HANDSHAKE(2),
    PLAYER_SNAPSHOT(3),
    UI_ACTION(4),
    SYNC_RESPONSE(5),
    MODULES_ANNOUNCE(6),
    MODULES_ACK(7);

    private final int wireId;

    PacketType(int wireId) {
        this.wireId = wireId;
    }

    public int wireId() {
        return wireId;
    }

    public static PacketType fromWireId(int id) {
        for (PacketType type : values()) {
            if (type.wireId == id) return type;
        }
        throw new IllegalArgumentException("Unknown AETHERIUM packet type: " + id);
    }
}
