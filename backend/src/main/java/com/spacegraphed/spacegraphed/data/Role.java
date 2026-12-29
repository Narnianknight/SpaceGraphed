package com.spacegraphed.spacegraphed.data;

import java.util.List;

/**
 * Explanation at <a href="https://planet4589.org/space/astro/web/roles.html">List of role codes</a>
 */
public class Role {
    public final String tag;
    public final String role;
    public final String roleClass;
    public final String translation;
    public final String unirole;

    /**
     * Constructs a role object with data from the role tags list
     * @param fields A list of elements from one role tag
     */
    public Role(List<String> fields) {
        this.tag = fields.get(0);
        this.role = fields.get(1);
        this.roleClass = fields.get(2);
        this.translation = fields.get(3);
        this.unirole = fields.get(4);
    }

    @Override
    public String toString() {
        return this.tag + " - " + this.translation;
    }
}
