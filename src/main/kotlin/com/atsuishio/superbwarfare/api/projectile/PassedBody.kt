package com.atsuishio.superbwarfare.api.projectile

class PassedBody {
    private var id: Int = -1
    private var step: Int = Int.MIN_VALUE

    fun passed(entityId: Int, onStep: Int) {
        require(entityId >= 0) { "Passed body id $entityId" }
        this.id = entityId
        this.step = onStep
    }

    fun excludedOn(onStep: Int): Int {
        return if (id >= 0 && onStep == step + 1) id else -1
    }
}
