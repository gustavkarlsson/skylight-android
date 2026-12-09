package se.gustavkarlsson.skylight.android.core.permissions

public class Permissions(
    private val map: Map<Permission, Access>,
) {
    init {
        val requiredKeys = Permission.entries
        val missingKeys = requiredKeys - map.keys
        require(missingKeys.isEmpty()) {
            "Keys missing: $missingKeys"
        }
    }

    public operator fun get(permission: Permission): Access {
        return checkNotNull(map[permission])
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Permissions

        if (map != other.map) return false

        return true
    }

    override fun hashCode(): Int {
        return map.hashCode()
    }

    override fun toString(): String {
        return "Permissions(map=$map)"
    }
}
