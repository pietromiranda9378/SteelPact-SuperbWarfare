package com.atsuishio.superbwarfare.api.vehicle.render;

import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Set;

public final class TrackerObserverSet<E> extends AbstractSet<E> {
    private Set<E> members = new ReferenceArraySet<>(1);

    @Override
    public boolean add(E member) {
        if (this.members instanceof ReferenceArraySet && this.members.size() == 1) {
            if (this.members.contains(member)) {
                return false;
            }

            Set<E> multiple = Collections.newSetFromMap(new IdentityHashMap<>());
            multiple.addAll(this.members);
            this.members = multiple;
        }

        return this.members.add(member);
    }

    @Override
    public boolean contains(Object member) {
        return this.members.contains(member);
    }

    @Override
    public boolean remove(Object member) {
        return this.members.remove(member);
    }

    @Override
    public int size() {
        return this.members.size();
    }

    @Override
    public int hashCode() {
        return this.members.hashCode();
    }

    @Override
    public Iterator<E> iterator() {
        return this.members.iterator();
    }

    @Override
    public void clear() {
        this.members.clear();
    }
}
